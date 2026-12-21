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

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostPhotoRepository postPhotoRepository;
    private final PostHashtagRepository postHashtagRepository;
    private final ShootingSettingRepository shootingSettingRepository;
    private final AuthRepository authRepository;

    // 게시글 상세 조회 (비회원은 loginUserId = null)
    @Transactional
    public PostDetailResponse getPostDetail(Long postId, Long loginUserId) {
        // 1. 삭제되지 않은 게시글 조회, 없으면 404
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