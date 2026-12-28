package starsoverme.domain.weather.converter;

import starsoverme.domain.weather.dto.WeatherResponse;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

public class WeatherConverter {

    private WeatherConverter() {
    }

    public static WeatherResponse toResponse(WeatherInfoEntity weather) {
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
                .build();
    }
}