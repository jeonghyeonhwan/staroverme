package starsoverme.domain.map.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MapPhotoMarkerResponse(
    Long photoId,
    Long postId,
    String title,
    String imageUrl,
    String location,
    LocalDateTime shootingDate,
    BigDecimal latitude,
    BigDecimal longitude,
    Long regionId,
    boolean mapVisible,
    int likeCount,
    int viewCount
) {
}
