package starsoverme.domain.spot.dto;

import java.math.BigDecimal;

public record ObservationSpotResponse(
        Long spotId,
        Long regionId,
        String spotName,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String description,
        String imageUrl
) {
}