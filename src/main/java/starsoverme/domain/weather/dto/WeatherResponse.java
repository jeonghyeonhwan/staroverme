package starsoverme.domain.weather.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class WeatherResponse {

    private Long regionId;
    private LocalDateTime targetAt;
    private BigDecimal temperature;
    private Integer humidity;
    private Integer precipitationProb;
    private Integer cloudCover;
    private Integer pm10;
    private Integer pm25;
}