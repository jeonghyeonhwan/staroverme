package starsoverme.domain.map.dto;

import lombok.Builder;

@Builder
public record MapPhotoMarkerResponse(
    Long postId,
    String title,
    String imageUrl,
    String location,
    String shootingTime,
    String description,
    Double latitude,
    Double longitude,
    String postUrl
    ) {
}


