package starsoverme.domain.weather.converter;

import starsoverme.domain.weather.dto.WeatherResponse;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.time.LocalTime;

public class WeatherConverter {

    private WeatherConverter() {
    }

    // moonset : 월출 이후의 월몰 시각 (다음날일 수 있어 따로 받음)
    public static WeatherResponse toResponse(WeatherInfoEntity weather, LocalTime moonset) {
        return WeatherResponse.builder()
                .regionId(weather.getRegionId())
                .targetAt(weather.getTargetAt())
                .temperature(weather.getTemperature())
                .humidity(weather.getHumidity())
                .precipitationProb(weather.getPrecipitationProb())
                .cloudCover(weather.getCloudCover())
                .pm10(weather.getPm10())
                .pm25(weather.getPm25())
                .moonAge(weather.getMoonAge())
                .moonPhase(weather.getMoonPhase())
                .moonrise(weather.getMoonrise())
                .moonset(moonset)
                .build();
    }
}