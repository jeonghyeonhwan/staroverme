package starsoverme.domain.map.converter;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import starsoverme.domain.map.dto.MapPostMarkerResponse;
import starsoverme.domain.map.dto.MapRegionResponse;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.region.entity.RegionEntity;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MapConverter {

    public static MapRegionResponse toRegionResponse(RegionEntity region) {
        return MapRegionResponse.builder()
                .regionId(region.getRegionId())
                .regionName(region.getRegionName())
                .latitude(region.getLatitude())
                .longitude(region.getLongitude())
                .build();
    }

    public static MapPostMarkerResponse toMarkerResponse(PostPhotoEntity photo) {

        PostEntity post = photo.getPost();

        return MapPostMarkerResponse.builder()
                .postId(post.getPostId())
                .title(post.getTitle())
                .writerNickname(post.getUser().getNickname())
                .thumbnailUrl(photo.getFilePath())
                .shootingLocationAddress(post.getShootingLocationAddress())
                .latitude(post.getLatitude())
                .longitude(post.getLongitude())
                .shootingDate(post.getShootingDate())
                .likeCount(post.getLikeCount())
                .viewCount(post.getViewCount())
                .build();
    }

}
