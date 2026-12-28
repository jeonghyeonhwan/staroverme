package starsoverme.domain.weather.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.moon.vo.MoonPhase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "weather_info")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WeatherInfoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long weatherId;

    private Long regionId;

    private LocalDateTime targetAt;

    // 기온
    @Column(precision = 4, scale = 1)
    private BigDecimal temperature;

    // 습도(%)
    private Integer humidity;

    // 강수확률(%)
    private Integer precipitationProb;

    // 구름량(%)
    private Integer cloudCover;

    // 미세먼지
    private Integer pm10;

    // 초미세먼지
    private Integer pm25;

    @Column(precision = 4, scale = 1)
    private BigDecimal moonAge;

    private String moonPhase;

    private LocalTime moonrise;

    private LocalTime moonset;

    // 수집한 시각
    private LocalDateTime collectedAt;

    @Builder
    public WeatherInfoEntity(Long regionId, LocalDateTime targetAt) {
        this.regionId = regionId;
        this.targetAt = targetAt;
    }

    // 월령 값 적용 (달의 위상은 월령으로 계산해서 함께 저장)
    public void updateMoonAge(BigDecimal moonAge) {
        this.moonAge = moonAge;
        this.moonPhase = MoonPhase.from(moonAge).getPhaseName();
        this.collectedAt = LocalDateTime.now();
    }

    // 월출, 월몰 시각 반영 (뜨거나 지지 않는 날은 null)
    public void updateMoonRiseSet(LocalTime moonrise, LocalTime moonset) {
        this.moonrise = moonrise;
        this.moonset = moonset;
        this.collectedAt = LocalDateTime.now();
    }

    // 기상청 값 하나 반영
    public void updateForecast(String category, String value) {
        switch (category) {
            case "TMP" -> this.temperature = new BigDecimal(value);
            case "REH" -> this.humidity = Integer.valueOf(value);
            case "POP" -> this.precipitationProb = Integer.valueOf(value);
            default -> {
                return;     // 안 쓰는 값은 무시
            }
        }
        this.collectedAt = LocalDateTime.now();
    }

    // 구름량 반영
    public void updateCloudCover(Integer cloudCover) {
        this.cloudCover = cloudCover;
        this.collectedAt = LocalDateTime.now();
    }

    // 미세먼지 반영
    public void updateAirQuality(Integer pm10, Integer pm25) {
        this.pm10 = pm10;
        this.pm25 = pm25;
        this.collectedAt = LocalDateTime.now();
    }
}