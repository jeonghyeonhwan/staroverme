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
    private BigDecimal moonAge;     // 월령(일), 수집 전이면 null
    private String moonPhase;       // 달의 위상, 수집 전이면 null
}