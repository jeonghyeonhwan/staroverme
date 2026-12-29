package starsoverme.domain.weather.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.domain.weather.client.AirClient;
import starsoverme.domain.weather.client.CloudClient;
import starsoverme.domain.weather.client.WeatherClient;
import starsoverme.domain.weather.converter.WeatherConverter;
import starsoverme.domain.weather.dto.AirResponse;
import starsoverme.domain.weather.dto.CloudResponse;
import starsoverme.domain.weather.dto.ForecastResponse;
import starsoverme.domain.weather.dto.WeatherResponse;
import starsoverme.domain.weather.entity.WeatherInfoEntity;
import starsoverme.domain.weather.repository.WeatherInfoRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
    private final AirClient airClient;
    private final WeatherInfoRepository weatherInfoRepository;
    private final RegionRepository regionRepository;

    // 현재 시각 이후의 날씨가 없는 지역이 있는지 확인 (달 수집이 만든 행은 기온이 비어 있음)
    @Transactional(readOnly = true)
    public boolean hasMissingWeather() {
        LocalDateTime currentHour = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);

        return regionRepository.findAll().stream()
                .anyMatch(region -> weatherInfoRepository
                        .findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(
                                region.getRegionId(), currentHour)
                        .filter(weather -> weather.getTemperature() != null)
                        .isEmpty());
    }

    @Transactional
    public void collectAll() {
        for (RegionEntity region : regionRepository.findAll()) {
            try {
                collect(region);
                collectCloud(region);
                collectAir(region);
                log.info("[날씨 수집] {} 완료", region.getRegionName());
            } catch (RuntimeException e) {
                // 한 지역이 실패해도 나머지는 계속 (실패한 지역은 전에 저장한 값 유지)
                log.error("[날씨 수집] {} 실패 : {}", region.getRegionName(), e.getClass().getSimpleName());
            }
        }
    }

    // 지역 한 곳의 현재 날씨 조회
    @Transactional(readOnly = true)
    public WeatherResponse getCurrentWeather(Long regionId) {
        LocalDateTime currentHour = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);

        return weatherInfoRepository
                .findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(regionId, currentHour)
                .map(weather -> WeatherConverter.toResponse(weather, findMoonset(weather)))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_WEATHER));
    }

    // 월출 이후의 월몰 시각 찾기 (당일 월몰이 없거나 월출보다 이르면 다음날 월몰, 수집 전이면 null)
    private LocalTime findMoonset(WeatherInfoEntity weather) {
        LocalTime moonrise = weather.getMoonrise();
        LocalTime moonset = weather.getMoonset();

        // 달이 뜨지 않는 날은 어제 뜬 달의 월몰이므로 당일 값 사용
        if (moonrise == null || (moonset != null && moonset.isAfter(moonrise))) {
            return moonset;
        }

        LocalDateTime tomorrow = weather.getTargetAt().toLocalDate().plusDays(1).atStartOfDay();
        return weatherInfoRepository
                .findFirstByRegionIdAndTargetAtGreaterThanEqualAndTargetAtLessThanAndMoonsetIsNotNull(
                        weather.getRegionId(), tomorrow, tomorrow.plusDays(1))
                .map(WeatherInfoEntity::getMoonset)
                .orElse(null);
    }

    private void collect(RegionEntity region) {
        List<ForecastResponse.Item> items = weatherClient.getForecast(region.getGridX(), region.getGridY());

        Map<LocalDateTime, WeatherInfoEntity> weatherMap = new HashMap<>();
        for (WeatherInfoEntity weather : weatherInfoRepository.findAllByRegionId(region.getRegionId())) {
            weatherMap.put(weather.getTargetAt(), weather);
        }

        for (ForecastResponse.Item item : items) {
            LocalDateTime targetAt = LocalDateTime.parse(item.fcstDate() + item.fcstTime(), FORMATTER);

            if (!weatherMap.containsKey(targetAt)) {
                weatherMap.put(targetAt, WeatherInfoEntity.builder()
                        .regionId(region.getRegionId())
                        .targetAt(targetAt)
                        .build());
            }
            weatherMap.get(targetAt).updateForecast(item.category(), item.fcstValue());
        }
        weatherInfoRepository.saveAll(weatherMap.values());
    }

    // 지역 한 곳의 구름량 수집
    private void collectCloud(RegionEntity region) {
        CloudResponse.Hourly hourly = cloudClient.getCloudCover(region.getLatitude(), region.getLongitude());

        Map<LocalDateTime, Integer> cloudMap = new HashMap<>();
        for (int i = 0; i < hourly.time().size(); i++) {
            cloudMap.put(hourly.time().get(i), hourly.cloudCover().get(i));
        }

        for (WeatherInfoEntity weather : weatherInfoRepository.findAllByRegionId(region.getRegionId())) {
            Integer cloudCover = cloudMap.get(weather.getTargetAt());
            if (cloudCover != null) {
                weather.updateCloudCover(cloudCover);
            }
        }
    }

    // 지역 한 곳의 미세먼지 수집
    private void collectAir(RegionEntity region) {
        String sidoName = region.getRegionName().substring(0, 2);
        List<AirResponse.Item> itemList = airClient.getAirQuality(sidoName);

        Integer pm10 = average(itemList.stream().map(AirResponse.Item::pm10Value).toList());
        Integer pm25 = average(itemList.stream().map(AirResponse.Item::pm25Value).toList());

        LocalDateTime start = LocalDateTime.now().minusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(24);

        for (WeatherInfoEntity weather : weatherInfoRepository.findAllByRegionId(region.getRegionId())) {
            LocalDateTime targetAt = weather.getTargetAt();
            if (targetAt.isAfter(start) && targetAt.isBefore(end)) {
                weather.updateAirQuality(pm10, pm25);
            }
        }
    }

    // 측정소 값들의 평균
    private Integer average(List<String> valueList) {
        int sum = 0;
        int count = 0;
        for (String value : valueList) {
            if (value != null && value.matches("[0-9]+")) {
                sum += Integer.parseInt(value);
                count++;
            }
        }

        if (count == 0) {
            log.error("[에어코리아 API] 쓸 수 있는 측정값이 없음");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }
        return sum / count;
    }
}