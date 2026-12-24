package starsoverme.domain.spot.converter;

import starsoverme.domain.spot.dto.ObservationSpotResponse;
import starsoverme.domain.spot.entity.ObservationSpotEntity;

public class ObservationSpotConverter {

    public static ObservationSpotResponse toObservationSpotResponse(
            ObservationSpotEntity spot) {
        return new ObservationSpotResponse(
                spot.getSpotId(),
                spot.getRegionId(),
                spot.getSpotName(),
                spot.getAddress(),
                spot.getLatitude(),
                spot.getLongitude(),
                spot.getDescription(),
                spot.getImageUrl()
        );
    }
}
