package starsoverme.domain.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record CloudResponse(Hourly hourly) {

    public record Hourly(
            List<LocalDateTime> time,
            @JsonProperty("cloud_cover") List<Integer> cloudCover
    ) {
    }
}