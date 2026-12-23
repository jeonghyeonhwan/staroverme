package starsoverme.domain.weather.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.domain.weather.client.WeatherClient;
import starsoverme.domain.weather.dto.ForecastResponse;
import starsoverme.domain.weather.entity.WeatherInfoEntity;
import starsoverme.domain.weather.repository.WeatherInfoRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.domain.weather.client.CloudClient;
import starsoverme.domain.weather.dto.CloudResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private final WeatherClient weatherClient;
    private final CloudClient cloudClient;
    private final WeatherInfoRepository weatherInfoRepository;
    private final RegionRepository regionRepository;

    @Transactional
    public void collectAll() {
        for (RegionEntity region : regionRepository.findAll()) {
            try {
                collect(region);
                collectCloud(region);
                log.info("[날씨 수집] {} 완료", region.getRegionName());
            } catch (BusinessException e) {
                // 한 지역이 실패해도 나머지는 계속 (실패한 지역은 전에 저장한 값 유지)
                log.error("[날씨 수집] {} 실패", region.getRegionName());
            }
        }
    }

    private void collect(RegionEntity region) {
        List<ForecastResponse.Item> items = weatherClient.getForecast(region.getGridX(), region.getGridY());

        Map<LocalDateTime, WeatherInfoEntity> weathers = new HashMap<>();
        for (WeatherInfoEntity weather : weatherInfoRepository.findAllByRegionId(region.getRegionId())) {
            weathers.put(weather.getTargetAt(), weather);
        }

        for (ForecastResponse.Item item : items) {
            LocalDateTime targetAt = LocalDateTime.parse(item.fcstDate() + item.fcstTime(), FORMATTER);

            if (!weathers.containsKey(targetAt)) {
                weathers.put(targetAt, WeatherInfoEntity.builder()
                        .regionId(region.getRegionId())
                        .targetAt(targetAt)
                        .build());
            }
            weathers.get(targetAt).updateForecast(item.category(), item.fcstValue());
        }
        weatherInfoRepository.saveAll(weathers.values());
    }

    // 지역 한 곳의 구름량 수집 (이미 저장된 시각에 구름량만 채움)
    private void collectCloud(RegionEntity region) {
        CloudResponse.Hourly hourly = cloudClient.getCloudCover(region.getLatitude(), region.getLongitude());

        // 시각으로 구름량을 찾을 수 있게 정리
        Map<LocalDateTime, Integer> clouds = new HashMap<>();
        for (int i = 0; i < hourly.time().size(); i++) {
            clouds.put(hourly.time().get(i), hourly.cloudCover().get(i));
        }

        for (WeatherInfoEntity weather : weatherInfoRepository.findAllByRegionId(region.getRegionId())) {
            Integer cloudCover = clouds.get(weather.getTargetAt());
            if (cloudCover != null) {
                weather.updateCloudCover(cloudCover);
            }
        }
    }
}