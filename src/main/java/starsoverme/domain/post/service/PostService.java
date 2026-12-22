package starsoverme.domain.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.follow.repository.FollowRepository;
import starsoverme.domain.post.converter.PostConverter;
import starsoverme.domain.post.dto.PostCreateRequest;
import starsoverme.domain.post.dto.PostCreateResponse;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.dto.PostLikeResponse;
import starsoverme.domain.post.dto.PostListResponse;
import starsoverme.domain.post.dto.PostReportRequest;
import starsoverme.domain.post.dto.PostUpdateRequest;
import starsoverme.domain.post.entity.HashtagEntity;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostHashtagEntity;
import starsoverme.domain.post.entity.PostLikeEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;
import starsoverme.domain.post.entity.ShootingSettingEntity;
import starsoverme.domain.post.repository.HashtagRepository;
import starsoverme.domain.post.repository.PostHashtagRepository;
import starsoverme.domain.post.repository.PostLikeRepository;
import starsoverme.domain.post.repository.PostPhotoRepository;
import starsoverme.domain.post.repository.PostReportRepository;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.domain.post.repository.ShootingSettingRepository;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private static final int PAGE_SIZE = 12;
    private static final String PREMIUM_ROLE = "PREMIUM";
    private final PostRepository postRepository;
    private final PostPhotoRepository postPhotoRepository;
    private final PostHashtagRepository postHashtagRepository;
    private final ShootingSettingRepository shootingSettingRepository;
    private final AuthRepository authRepository;
    private final HashtagRepository hashtagRepository;
    private final PostPhotoStorage postPhotoStorage;
    private final PostLikeRepository postLikeRepository;
    private final PostReportRepository postReportRepository;
    private final FollowRepository followRepository;
    private final RegionRepository regionRepository;

    // 게시글 상세 조회
    @Transactional
    public PostDetailResponse getPostDetail(Long postId, Long loginUserId) {
        // 1. 삭제되지 않은 게시글 조회
        PostEntity post = getViewablePost(postId, loginUserId);

        // 2. 조회수 증가
        post.increaseViewCount();

        // 3. 사진, 해시태그 조회
        List<PostPhotoEntity> photoList =
                postPhotoRepository.findByPost_PostIdOrderByRepresentativeDescPhotoIdAsc(postId);
        List<PostHashtagEntity> postHashtagList = postHashtagRepository.findByPost_PostId(postId);

        // 4. 촬영 설정값: 권한이 있을 때만 조회
        boolean owner = loginUserId != null && post.isOwner(loginUserId);
        boolean canViewSetting = owner || isPremiumUser(loginUserId);
        boolean liked = loginUserId != null
                && postLikeRepository.existsByPost_PostIdAndUser_UserId(postId, loginUserId);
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
                liked,
                !canViewSetting
        );
    }

    // 게시글 목록 조회
    @Transactional(readOnly = true)
    public PostListResponse getPostList(
            String keyword,
            Long regionId,
            String sort,
            int page,
            boolean followOnly,
            Long loginUserId
    ) {
        if (followOnly) {
            requireLogin(loginUserId);
        }
        // 1. 빈 검색어는 null로 바꿈
        String searchKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        // 2. 페이징
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, toSort(sort));

        // 3. 조건에 맞는 게시글 조회
        Slice<PostEntity> postSlice = postRepository.searchPostList(
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                loginUserId,
                followOnly,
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

    // 게시글 작성 (대표 사진 1장 필수, 추가 사진 선택)
    @Transactional
    public PostCreateResponse createPost(
            PostCreateRequest request,
            MultipartFile representativePhoto,
            List<MultipartFile> photoList,
            Long loginUserId
    ) {
        // 1. 작성자 확인
        requireLogin(loginUserId);
        AuthEntity user = authRepository.findById(loginUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_REQUIRED));

        // 2. 대표 사진 필수
        if (representativePhoto == null || representativePhoto.isEmpty()) {
            throw new BusinessException(ErrorCode.REQUIRED_REPRESENTATIVE_PHOTO);
        }

        // 3. 게시글 저장
        Long regionId = findNearestRegionId(request.getLatitude(), request.getLongitude());
        PostEntity post = postRepository.save(PostConverter.toEntity(request, user, regionId));

        // 4. 사진 저장: 대표 사진 먼저 → 추가 사진 순서
        savePhoto(post, user, representativePhoto, true);
        savePhotoList(post, user, photoList);

        // 5. 해시태그 저장
        saveHashtagList(post, request.getHashtagList());

        // 6. 촬영 설정값 저장 (입력한 값이 있을 때만)
        ShootingSettingEntity shootingSetting =
                PostConverter.toShootingSettingEntity(post.getPostId(), request);
        if (shootingSetting != null) {
            shootingSettingRepository.save(shootingSetting);
        }

        return PostConverter.toCreateResponse(post);
    }

    // 사진 파일 저장 + 사진 정보 DB 저장
    private void savePhoto(
            PostEntity post,
            AuthEntity user,
            MultipartFile file,
            boolean representative
    ) {
        String filePath = postPhotoStorage.store(file);
        postPhotoRepository.save(PostPhotoEntity.builder()
                .post(post)
                .user(user)
                .filePath(filePath)
                .representative(representative)
                .build());
    }
    // 기타 사진 여러 장 저장
    private void savePhotoList(
            PostEntity post,
            AuthEntity user,
            List<MultipartFile> photoList
    ) {
        if (photoList == null) {
            return;
        }
        for (MultipartFile photo : photoList) {
            if (!photo.isEmpty()) {
                savePhoto(post, user, photo, false);
            }
        }
    }

    // 사진 수정
    private void updatePhotoList(
            PostEntity post,
            List<Long> deletePhotoIdList,
            MultipartFile representativePhoto,
            List<MultipartFile> photoList
    ) {
        boolean representativeChanged = representativePhoto != null && !representativePhoto.isEmpty();
        List<Long> deleteIdList = (deletePhotoIdList == null) ? List.of() : deletePhotoIdList;
        List<PostPhotoEntity> currentPhotoList =
                postPhotoRepository.findByPost_PostIdOrderByRepresentativeDescPhotoIdAsc(post.getPostId());
        for (PostPhotoEntity photo : currentPhotoList) {
            boolean deleteRequested = deleteIdList.contains(photo.getPhotoId());
            if (photo.isRepresentative() && deleteRequested && !representativeChanged) {
                throw new BusinessException(ErrorCode.REQUIRED_REPRESENTATIVE_PHOTO);
            }
            if (deleteRequested || (photo.isRepresentative() && representativeChanged)) {
                postPhotoRepository.delete(photo);
            }
        }
        if (representativeChanged) {
            savePhoto(post, post.getUser(), representativePhoto, true);
        }
        savePhotoList(post, post.getUser(), photoList);
    }

    // 해시태그 저장: '#' 제거, 공백 정리, 중복 제외, 이미 있는 태그 재사용
    private void saveHashtagList(PostEntity post, List<String> hashtagList) {
        if (hashtagList == null) {
            return;
        }
        Set<String> tagNameSet = new LinkedHashSet<>();
        for (String hashtag : hashtagList) {
            if (hashtag == null) {
                continue;
            }
            String tagName = hashtag.replace("#", "").trim().toLowerCase();
            if (!tagName.isEmpty()) {
                tagNameSet.add(tagName);
            }
        }

        for (String tagName : tagNameSet) {
            HashtagEntity hashtag = hashtagRepository.findByTagName(tagName)
                    .orElseGet(() -> hashtagRepository.save(HashtagEntity.builder()
                            .tagName(tagName)
                            .build()));
            postHashtagRepository.save(PostHashtagEntity.builder()
                    .post(post)
                    .hashtag(hashtag)
                    .build());
        }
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
                .map(user -> PREMIUM_ROLE.equals(user.getRole()))
                .orElse(false);
    }

    // 게시글 수정
    @Transactional
    public void updatePost(
            Long postId,
            PostUpdateRequest request,
            MultipartFile representativePhoto,
            List<MultipartFile> photoList,
            Long loginUserId
    ) {
        // 1. 수정할 게시글 조회 + 작성자 확인
        PostEntity post = getOwnedPost(postId, loginUserId);

        // 2. 게시글 내용 수정
        post.update(
                findNearestRegionId(request.getLatitude(), request.getLongitude()),
                request.getTitle(),
                request.getContent(),
                request.getVisibility(),
                request.getShootingLocationAddress(),
                request.getLatitude(),
                request.getLongitude(),
                request.getShootingDate()
        );

        // 3. 해시태그: 기존 연결을 모두 지우고 새로 저장
        postHashtagRepository.deleteAllByPostId(postId);
        saveHashtagList(post, request.getHashtagList());

        // 4. 촬영 설정값 수정
        updateShootingSetting(postId, request);

        // 5. 사진 수정
        updatePhotoList(post, request.getDeletePhotoIdList(), representativePhoto, photoList);
    }

    // 게시글 삭제
    @Transactional
    public void deletePost(Long postId, Long loginUserId) {
        PostEntity post = getOwnedPost(postId, loginUserId);
        post.delete();
    }

    // 좋아요 등록
    @Transactional
    public PostLikeResponse likePost(Long postId, Long loginUserId) {
        // 1. 로그인 확인 + 삭제되지 않은 게시글 조회
        requireLogin(loginUserId);
        PostEntity post = getViewablePost(postId, loginUserId);

        // 2. 이미 눌렀으면 거절 (같은 회원·게시글 중복 방지)
        if (postLikeRepository.existsByPost_PostIdAndUser_UserId(postId, loginUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_LIKE);
        }

        // 3. 좋아요 저장 + 게시글 좋아요 수 증가
        AuthEntity user = authRepository.getReferenceById(loginUserId);
        postLikeRepository.save(PostLikeEntity.builder()
                .post(post)
                .user(user)
                .build());
        post.increaseLikeCount();

        return PostConverter.toLikeResponse(post, true);
    }

    // 좋아요 취소
    @Transactional
    public PostLikeResponse unlikePost(Long postId, Long loginUserId) {
        // 1. 로그인 확인 + 삭제되지 않은 게시글 조회
        requireLogin(loginUserId);
        PostEntity post = getNormalPost(postId);

        // 2. 누른 적 없으면 거절
        PostLikeEntity postLike = postLikeRepository.findByPost_PostIdAndUser_UserId(postId, loginUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_LIKE));

        // 3. 좋아요 삭제 + 게시글 좋아요 수 감소
        postLikeRepository.delete(postLike);
        post.decreaseLikeCount();

        return PostConverter.toLikeResponse(post, false);
    }

    // 게시글 신고
    @Transactional
    public void reportPost(
            Long postId,
            PostReportRequest request,
            Long loginUserId
    ) {
        // 1. 로그인 확인 + 게시글 조회
        requireLogin(loginUserId);
        PostEntity post = getViewablePost(postId, loginUserId);

        // 2. 신고 2번 거절
        if (postReportRepository.existsByPost_PostIdAndReporter_UserId(postId, loginUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_REPORT);
        }

        // 3. 신고 저장
        AuthEntity reporter = authRepository.getReferenceById(loginUserId);
        postReportRepository.save(PostConverter.toReportEntity(request, post, reporter));
    }

    // 삭제되지 않은 게시글 조회
    private PostEntity getNormalPost(Long postId) {
        return postRepository.findByPostIdAndStatus(postId, PostStatus.NORMAL)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_POST));
    }

    // 볼수있는 게시글 조회
    private PostEntity getViewablePost(Long postId, Long loginUserId) {
        PostEntity post = getNormalPost(postId);
        if (post.getVisibility() == PostVisibility.PUBLIC) {
            return post;
        }

        boolean viewable = loginUserId != null
                && (post.isOwner(loginUserId)
                || followRepository.existsByFromUserIdAndToUserId(loginUserId, post.getUser().getUserId()));
        if (!viewable) {
            throw new BusinessException(ErrorCode.FOLLOWER_ONLY_POST);
        }
        return post;
    }

    // 삭제되지 않은 게시글을 찾고, 로그인 사용자가 작성자인지 확인
    private PostEntity getOwnedPost(Long postId, Long loginUserId) {
        requireLogin(loginUserId);
        PostEntity post = getNormalPost(postId);
        if (!post.isOwner(loginUserId)) {
            throw new BusinessException(ErrorCode.NOT_POST_OWNER);
        }
        return post;
    }

    // 촬영 설정값: 없던 걸 입력하면 새로 저장, 있던 걸 비우면 삭제, 그 외엔 수정
    private void updateShootingSetting(Long postId, PostUpdateRequest request) {
        ShootingSettingEntity shootingSetting = shootingSettingRepository.findById(postId).orElse(null);

        if (request.isShootingSettingEmpty()) {
            if (shootingSetting != null) {
                shootingSettingRepository.delete(shootingSetting);
            }
            return;
        }

        if (shootingSetting == null) {
            shootingSettingRepository.save(PostConverter.toShootingSettingEntity(postId, request));
            return;
        }

        shootingSetting.update(
                request.getCamera(),
                request.getLens(),
                request.getIso(),
                request.getAperture(),
                request.getShutterSpeed(),
                request.getFocalLength()
        );
    }

    // 로그인하지 않았으면 401 (토큰이 없으면 loginUserId가 null)
    private void requireLogin(Long loginUserId) {
        if (loginUserId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
    }

    // 좌표에서 가장 가까운 지역 번호 찾기 (좌표가 없으면 null)
    private Long findNearestRegionId(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }

        return regionRepository.findAll().stream()
                .min(Comparator.comparingDouble(region -> calculateDistance(region, latitude, longitude)))
                .map(RegionEntity::getRegionId)
                .orElse(null);
    }

    // 두 좌표의 거리 비교 (경도 1도는 위도 1도보다 짧아서 cos으로 보정)
    private double calculateDistance(
            RegionEntity region,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        double latitudeGap = region.getLatitude().subtract(latitude).doubleValue();
        double longitudeGap = region.getLongitude().subtract(longitude).doubleValue()
                * Math.cos(Math.toRadians(latitude.doubleValue()));
        return Math.hypot(latitudeGap, longitudeGap);
    }
}