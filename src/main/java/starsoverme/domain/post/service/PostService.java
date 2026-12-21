package starsoverme.domain.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import starsoverme.domain.auth.dto.Role;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.post.converter.PostConverter;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostHashtagEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.ShootingSettingEntity;
import starsoverme.domain.post.repository.PostHashtagRepository;
import starsoverme.domain.post.repository.PostPhotoRepository;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.domain.post.repository.ShootingSettingRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import starsoverme.domain.post.dto.PostListResponse;
import starsoverme.domain.post.entity.PostVisibility;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private static final int PAGE_SIZE = 12;
    private final PostRepository postRepository;
    private final PostPhotoRepository postPhotoRepository;
    private final PostHashtagRepository postHashtagRepository;
    private final ShootingSettingRepository shootingSettingRepository;
    private final AuthRepository authRepository;

    // 게시글 상세 조회
    @Transactional
    public PostDetailResponse getPostDetail(Long postId, Long loginUserId) {
        // 1. 삭제되지 않은 게시글 조회
        PostEntity post = postRepository.findByPostIdAndStatus(postId, PostStatus.NORMAL)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않거나 삭제된 게시글입니다."
                ));

        // 2. 조회수 증가
        post.increaseViewCount();

        // 3. 사진, 해시태그 조회
        List<PostPhotoEntity> photoList = postPhotoRepository.findByPost_PostIdOrderByPhotoIdAsc(postId);
        List<PostHashtagEntity> postHashtagList = postHashtagRepository.findByPost_PostId(postId);

        // 4. 촬영 설정값: 권한이 있을 때만 조회
        boolean owner = loginUserId != null && post.isOwner(loginUserId);
        boolean canViewSetting = owner || isPremiumUser(loginUserId);
        ShootingSettingEntity shootingSetting = null;
        if (canViewSetting) {
            shootingSetting = shootingSettingRepository.findById(postId).orElse(null);
        }

        // 5. 엔티티 -> 응답 DTO 변환
        return PostConverter.toDetailResponse(
                post,
                photoList,
                postHashtagList,
                shootingSetting,
                owner,
                !canViewSetting
        );
    }

    // 게시글 목록 조회 (전체 공개 + 삭제 안 된 글만)
    // 팔로우 기능 머지 후 팔로우 공개 글, 팔로우 글만 보기 추가!!! 까먹지말기!!!
    @Transactional(readOnly = true)
    public PostListResponse getPostList(
            String keyword,
            Long regionId,
            String sort,
            int page
    ) {
        // 1. 빈 검색어는 null로 바꿔서 "검색 안 함"으로 처리
        String searchKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        // 2. 페이징
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, toSort(sort));

        // 3. 조건에 맞는 게시글 조회
        Slice<PostEntity> postSlice = postRepository.searchPostList(
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                regionId,
                searchKeyword,
                pageable
        );

        // 4. 게시글들의 대표 사진을 한 번에 조회
        List<Long> postIdList = postSlice.getContent().stream()
                .map(PostEntity::getPostId)
                .toList();
        Map<Long, String> thumbnailMap = postPhotoRepository
                .findByPost_PostIdInAndRepresentativeTrue(postIdList).stream()
                .collect(Collectors.toMap(
                        photo -> photo.getPost().getPostId(),
                        PostPhotoEntity::getFilePath,
                        (first, second) -> first
                ));

        // 5. 엔티티 -> 응답 DTO
        return PostConverter.toListResponse(postSlice, thumbnailMap);
    }

    // 정렬 -> 같은 값이면 최신 글이 먼저
    private Sort toSort(String sort) {
        if ("likes".equals(sort)) {
            return Sort.by(Sort.Direction.DESC, "likeCount", "postId");
        }
        if ("views".equals(sort)) {
            return Sort.by(Sort.Direction.DESC, "viewCount", "postId");
        }
        return Sort.by(Sort.Direction.DESC, "createdAt", "postId");
    }

    // 유료회원 여부
    private boolean isPremiumUser(Long userId) {
        if (userId == null) {
            return false;
        }
        return authRepository.findById(userId)
                .map(user -> Role.PREMIUM.name().equals(user.getRole()))
                .orElse(false);
    }
}