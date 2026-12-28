package starsoverme.domain.observation.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ObservationIndexCalculatorTest {

    private static final BigDecimal DARK = BigDecimal.ZERO;

    @Test
    @DisplayName("계산 : 서울 17시 예시 값이면 59.45점을 반올림해 59점이다")
    void calculate_example() {
        WeatherInfoEntity weather = weather(40, 0, "19.5", 60, 35, 12);

        assertThat(ObservationIndexCalculator.calculate(weather, new BigDecimal("47.03"))).hasValue(59);
    }

    @Test
    @DisplayName("계산 : 모든 조건이 가장 좋으면 100점, 가장 나쁘면 0점이다")
    void calculate_bestAndWorst() {
        assertThat(ObservationIndexCalculator.calculate(weather(0, 0, "0.0", 0, 0, 0), DARK)).hasValue(100);
        // 광공해, 미세먼지가 최댓값을 넘어도 음수가 되지 않음
        assertThat(ObservationIndexCalculator.calculate(
                weather(100, 100, "14.8", 100, 300, 200), new BigDecimal("168"))).hasValue(0);
    }

    @Test
    @DisplayName("계산 : 강수확률이 60% 이상이면 총점은 20점을 넘지 않는다")
    void calculate_rainLimit() {
        assertThat(ObservationIndexCalculator.calculate(weather(0, 59, "0.0", 0, 0, 0), DARK)).hasValue(91);
        assertThat(ObservationIndexCalculator.calculate(weather(0, 60, "0.0", 0, 0, 0), DARK)).hasValue(20);
    }

    @Test
    @DisplayName("계산 : 월령과 미세먼지가 없으면 남은 배점(75점)을 100점으로 환산한다")
    void calculate_withoutOptional() {
        // (구름 15 + 강수 15 + 광공해 20 + 습도 5) / 75 = 73.3
        assertThat(ObservationIndexCalculator.calculate(weather(50, 0, null, 50, null, null), DARK)).hasValue(73);
    }

    @Test
    @DisplayName("계산 : 구름량, 강수확률, 광공해 중 하나라도 없으면 계산하지 않는다")
    void calculate_withoutRequired() {
        assertThat(ObservationIndexCalculator.calculate(weather(null, 0, "0.0", 0, 0, 0), DARK)).isEmpty();
        assertThat(ObservationIndexCalculator.calculate(weather(0, null, "0.0", 0, 0, 0), DARK)).isEmpty();
        assertThat(ObservationIndexCalculator.calculate(weather(0, 0, "0.0", 0, 0, 0), null)).isEmpty();
    }

    private WeatherInfoEntity weather(
            Integer cloud,
            Integer rain,
            String moonAge,
            Integer humidity,
            Integer pm10,
            Integer pm25
    ) {
        WeatherInfoEntity weather = WeatherInfoEntity.builder()
                .regionId(1L)
                .targetAt(LocalDateTime.of(2026, 12, 28, 17, 0))
                .build();
        weather.updateCloudCover(cloud);
        weather.updateAirQuality(pm10, pm25);
        if (rain != null) {
            weather.updateForecast("POP", String.valueOf(rain));
        }
        if (humidity != null) {
            weather.updateForecast("REH", String.valueOf(humidity));
        }
        if (moonAge != null) {
            weather.updateMoonAge(new BigDecimal(moonAge));
        }
        return weather;
    }
}
