package starsoverme.domain.post.converter;

import starsoverme.domain.post.dto.PostDetailResponse;
import starsoverme.domain.post.dto.ShootingSettingResponse;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostHashtagEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.ShootingSettingEntity;

import java.util.List;

// 게시글 Entity <-> DTO 변환
public final class PostConverter {

    // 객체로 만들 일 없는 도구 클래스라 생성자를 막음 (AuthConverter와 같은 방식)
    private PostConverter() {
    }

    // [Entity] 게시글 + 사진 + 해시태그 + 설정값 -> [DTO]
    public static PostDetailResponse toDetailResponse(
            PostEntity post,
            List<PostPhotoEntity> photoList,
            List<PostHashtagEntity> postHashtagList,
            ShootingSettingEntity shootingSetting,
            boolean owner,
            boolean shootingSettingLocked
    ) {
        // 사진 엔티티 목록 -> 파일 경로 문자열 목록
        List<String> photoUrlList = photoList.stream()
                .map(PostPhotoEntity::getFilePath)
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
                .photoUrlList(photoUrlList)
                .hashtagList(hashtagList)
                .owner(owner)
                .shootingSettingLocked(shootingSettingLocked)
                .shootingSetting(toShootingSettingResponse(shootingSetting))
                .build();
    }

    // [Entity] 촬영 설정값 -> [DTO] 설정값 응답 (없거나 잠금이면 null)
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
}