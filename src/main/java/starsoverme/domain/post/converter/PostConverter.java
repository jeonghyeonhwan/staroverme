package starsoverme.domain.post.converter;

import org.springframework.data.domain.Slice;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.dto.PostCreateRequest;
import starsoverme.domain.post.dto.PostCreateResponse;
import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.dto.PostLikeResponse;
import starsoverme.domain.post.dto.PostListResponse;
import starsoverme.domain.post.dto.PostReportRequest;
import starsoverme.domain.post.dto.PostSummaryResponse;
import starsoverme.domain.post.dto.PostUpdateRequest;
import starsoverme.domain.post.dto.ShootingSettingResponse;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostHashtagEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostReportEntity;
import starsoverme.domain.post.entity.ShootingSettingEntity;
import starsoverme.domain.post.dto.PostPhotoResponse;

import java.util.List;
import java.util.Map;

public final class PostConverter {
    private PostConverter() {
    }

    // [Entity] 게시글 + 사진 + 해시태그 + 설정값 -> DTO
    public static PostDetailResponse toDetailResponse(
            PostEntity post,
            List<PostPhotoEntity> photoList,
            List<PostHashtagEntity> postHashtagList,
            ShootingSettingEntity shootingSetting,
            boolean owner,
            boolean liked,
            boolean shootingSettingLocked
    ) {
        // 사진 엔티티 목록 -> 파일 경로 문자열 목록
        List<PostPhotoResponse> photoResponseList = photoList.stream()
                .map(PostConverter::toPhotoResponse)
                .toList();

        // 해시태그 연결 목록 -> 태그 이름 문자열 목록
        List<String> hashtagList = postHashtagList.stream()
                .map(postHashtag -> postHashtag.getHashtag().getTagName())
                .toList();

        return PostDetailResponse.builder()
                .postId(post.getPostId())
                .writerId(post.getUser().getUserId())
                .writerNickname(post.getUser().getNickname())
                .title(post.getTitle())
                .content(post.getContent())
                .visibility(post.getVisibility())
                .shootingLocationAddress(post.getShootingLocationAddress())
                .latitude(post.getLatitude())
                .longitude(post.getLongitude())
                .shootingDate(post.getShootingDate())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .createdAt(post.getCreatedAt())
                .photoList(photoResponseList)
                .hashtagList(hashtagList)
                .owner(owner)
                .liked(liked)
                .shootingSettingLocked(shootingSettingLocked)
                .shootingSetting(toShootingSettingResponse(shootingSetting))
                .build();
    }

    // [Entity] 촬영 설정값 -> DTO
    public static ShootingSettingResponse toShootingSettingResponse(ShootingSettingEntity setting) {
        if (setting == null) {
            return null;
        }
        return ShootingSettingResponse.builder()
                .camera(setting.getCamera())
                .lens(setting.getLens())
                .iso(setting.getIso())
                .aperture(setting.getAperture())
                .shutterSpeed(setting.getShutterSpeed())
                .focalLength(setting.getFocalLength())
                .build();
    }

    // [Entity] 게시글 + 썸네일 경로 -> DTO
    public static PostSummaryResponse toSummaryResponse(PostEntity post, String thumbnailUrl) {
        return PostSummaryResponse.builder()
                .postId(post.getPostId())
                .title(post.getTitle())
                .writerNickname(post.getUser().getNickname())
                .thumbnailUrl(thumbnailUrl)
                .shootingLocationAddress(post.getShootingLocationAddress())
                .likeCount(post.getLikeCount())
                .viewCount(post.getViewCount())
                .createdAt(post.getCreatedAt())
                .build();
    }

    // [Entity] 게시글 목록(Slice) + 썸네일 맵 -> DTO
    public static PostListResponse toListResponse(Slice<PostEntity> postSlice, Map<Long, String> thumbnailMap) {
        List<PostSummaryResponse> postList = postSlice.getContent().stream()
                .map(post -> toSummaryResponse(post, thumbnailMap.get(post.getPostId())))
                .toList();

        return PostListResponse.builder()
                .postList(postList)
                .page(postSlice.getNumber())
                .hasNext(postSlice.hasNext())
                .build();
    }

    // [DTO] 작성 요청 + 작성자 -> [Entity] 게시글
    public static PostEntity toEntity(
            PostCreateRequest request,
            AuthEntity user,
            Long regionId
    ) {
        return PostEntity.builder()
                .user(user)
                .regionId(regionId)
                .title(request.getTitle())
                .content(request.getContent())
                .visibility(request.getVisibility())
                .shootingLocationAddress(request.getShootingLocationAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .shootingDate(request.getShootingDate())
                .build();
    }

    // [DTO] 작성 요청 -> [Entity] 촬영 설정값
    public static ShootingSettingEntity toShootingSettingEntity(Long postId, PostCreateRequest request) {
        boolean empty = request.getCamera() == null
                && request.getLens() == null
                && request.getIso() == null
                && request.getAperture() == null
                && request.getShutterSpeed() == null
                && request.getFocalLength() == null;
        if (empty) {
            return null;
        }
        return ShootingSettingEntity.builder()
                .postId(postId)
                .camera(request.getCamera())
                .lens(request.getLens())
                .iso(request.getIso())
                .aperture(request.getAperture())
                .shutterSpeed(request.getShutterSpeed())
                .focalLength(request.getFocalLength())
                .build();
    }

    // [Entity] 게시글 -> [DTO] 작성 결과
    public static PostCreateResponse toCreateResponse(PostEntity post) {
        return PostCreateResponse.builder()
                .postId(post.getPostId())
                .build();
    }

    // [DTO] 수정 요청 -> [Entity] 촬영 설정값
    public static ShootingSettingEntity toShootingSettingEntity(Long postId, PostUpdateRequest request) {
        return ShootingSettingEntity.builder()
                .postId(postId)
                .camera(request.getCamera())
                .lens(request.getLens())
                .iso(request.getIso())
                .aperture(request.getAperture())
                .shutterSpeed(request.getShutterSpeed())
                .focalLength(request.getFocalLength())
                .build();
    }

    // [Entity] 게시글 + 좋아요 -> [DTO] 좋아요
    public static PostLikeResponse toLikeResponse(PostEntity post, boolean liked) {
        return PostLikeResponse.builder()
                .postId(post.getPostId())
                .liked(liked)
                .likeCount(post.getLikeCount())
                .build();
    }

    // [DTO] 신고 요청 + 게시글 + 신고자 -> [Entity] 신고
    public static PostReportEntity toReportEntity(
            PostReportRequest request,
            PostEntity post,
            AuthEntity reporter
    ) {
        return PostReportEntity.builder()
                .post(post)
                .reporter(reporter)
                .reason(request.getReason().trim())
                .build();
    }

    // [Entity] 게시글 사진 -> DTO
    public static PostPhotoResponse toPhotoResponse(PostPhotoEntity photo) {
        return PostPhotoResponse.builder()
                .photoId(photo.getPhotoId())
                .photoUrl(photo.getFilePath())
                .representative(photo.isRepresentative())
                .build();
    }
}