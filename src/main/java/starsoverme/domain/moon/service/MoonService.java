package starsoverme.domain.moon.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import starsoverme.domain.moon.client.MoonClient;
import starsoverme.domain.moon.client.MoonRiseSetClient;
import starsoverme.domain.moon.dto.MoonRiseSetResponse;
import starsoverme.domain.moon.repository.MoonRepository;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;
import starsoverme.exceptions.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MoonService {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmm[ss]");
    private static final int COLLECT_DAYS = 7;     // 월령, 월출, 월몰을 한 번에 가져오는 일수

    private final MoonClient moonClient;
    private final MoonRiseSetClient moonRiseSetClient;
    private final MoonRepository moonRepository;
    private final RegionRepository regionRepository;

    // 오늘부터 일주일치 월령 저장 (이미 값이 있는 날짜는 API 호출 안 함)
    @Transactional
    public void collectMoonAge() {
        LocalDate today = LocalDate.now(KOREA);
        List<RegionEntity> regionList = regionRepository.findAll();

        // 1. 모든 지역의 일주일치 날씨 행을 날짜별로 묶기
        Map<LocalDate, List<WeatherInfoEntity>> weatherMap = moonRepository
                .findAllByTargetAtGreaterThanEqualAndTargetAtLessThan(
                        today.atStartOfDay(), today.plusDays(COLLECT_DAYS).atStartOfDay())
                .stream()
                .collect(Collectors.groupingBy(weather -> weather.getTargetAt().toLocalDate()));

        // 2. 하루씩 채우기
        for (int i = 0; i < COLLECT_DAYS; i++) {
            LocalDate date = today.plusDays(i);
            fillMoonAge(regionList, date, weatherMap.getOrDefault(date, List.of()));
        }
    }

    // 하루치 월령 채우기 (월령은 모든 지역이 같은 값)
    private void fillMoonAge(List<RegionEntity> regionList, LocalDate date, List<WeatherInfoEntity> weatherList) {
        // 1. 월령이나 달의 위상이 빈 행과, 그 날짜에 날씨 행이 없는 지역 찾기
        List<WeatherInfoEntity> emptyList = weatherList.stream()
                .filter(weather -> weather.getMoonAge() == null || weather.getMoonPhase() == null)
                .toList();
        List<RegionEntity> noRowRegionList = regionList.stream()
                .filter(region -> weatherList.stream()
                        .noneMatch(weather -> region.getRegionId().equals(weather.getRegionId())))
                .toList();

        // 2. 채울 곳이 없으면 넘어가기
        if (emptyList.isEmpty() && noRowRegionList.isEmpty()) {
            return;
        }

        try {
            // 3. 같은 날짜에 이미 값이 있으면 그 값을 쓰고, 없으면 API로 가져오기 (1회 호출)
            BigDecimal moonAge = weatherList.stream()
                    .map(WeatherInfoEntity::getMoonAge)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElseGet(() -> moonClient.getMoonAge(date));

            // 4. 빈 행은 채우고, 날씨 행이 없는 지역은 0시 행을 만들어 저장
            for (WeatherInfoEntity weather : emptyList) {
                weather.updateMoonAge(moonAge);
            }
            for (RegionEntity region : noRowRegionList) {
                WeatherInfoEntity weather = createMidnightWeather(region, date);
                weather.updateMoonAge(moonAge);
                moonRepository.save(weather);
            }
            log.info("[월령 수집] {} : {} ({}건)", date, moonAge, emptyList.size() + noRowRegionList.size());
        } catch (BusinessException e) {
            // 하루가 실패해도 나머지는 계속 (다음 수집 때 다시 시도)
            log.error("[월령 수집] {} 실패", date);
        }
    }

    // 지역마다 오늘부터 일주일치 월출, 월몰 시각 저장 (이미 값이 있는 날짜는 API 호출 안 함)
    @Transactional
    public void collectMoonRiseSet() {
        LocalDate today = LocalDate.now(KOREA);

        for (RegionEntity region : regionRepository.findAll()) {
            // 1. 그 지역의 일주일치 날씨 행을 날짜별로 묶기
            Map<LocalDate, List<WeatherInfoEntity>> weatherMap = moonRepository
                    .findAllByRegionIdAndTargetAtGreaterThanEqualAndTargetAtLessThan(
                            region.getRegionId(), today.atStartOfDay(), today.plusDays(COLLECT_DAYS).atStartOfDay())
                    .stream()
                    .collect(Collectors.groupingBy(weather -> weather.getTargetAt().toLocalDate()));

            // 2. 하루씩 채우기
            for (int i = 0; i < COLLECT_DAYS; i++) {
                LocalDate date = today.plusDays(i);
                fillMoonRiseSet(region, date, weatherMap.getOrDefault(date, List.of()));
            }
        }
    }

    // 지역 한 곳의 하루치 월출, 월몰 채우기
    private void fillMoonRiseSet(RegionEntity region, LocalDate date, List<WeatherInfoEntity> weatherList) {
        List<WeatherInfoEntity> emptyList = weatherList.stream()
                .filter(weather -> !hasMoonRiseSet(weather))
                .toList();

        // 1. 모든 행에 이미 값이 있으면 넘어가기
        if (!weatherList.isEmpty() && emptyList.isEmpty()) {
            return;
        }

        // 2. 같은 날짜에 값이 있는 행이 있으면 API 호출 없이 복사
        Optional<WeatherInfoEntity> filled = weatherList.stream().filter(this::hasMoonRiseSet).findFirst();
        if (filled.isPresent()) {
            for (WeatherInfoEntity weather : emptyList) {
                weather.updateMoonRiseSet(filled.get().getMoonrise(), filled.get().getMoonset());
            }
            log.info("[월출·월몰 수집] {} {} : 기존 값 복사 ({}건)", date, region.getRegionName(), emptyList.size());
            return;
        }

        try {
            // 3. 값이 하나도 없으면 API로 가져오기 (1회 호출)
            MoonRiseSetResponse.Item item = moonRiseSetClient
                    .getMoonRiseSet(date, region.getLatitude(), region.getLongitude());
            LocalTime moonrise = toLocalTime(item.moonrise());
            LocalTime moonset = toLocalTime(item.moonset());

            // 4. 날씨 행이 없는 날짜는 0시 행을 만들어 저장 (기온 등은 나중에 날씨 수집이 채움)
            if (weatherList.isEmpty()) {
                WeatherInfoEntity weather = createMidnightWeather(region, date);
                weather.updateMoonRiseSet(moonrise, moonset);
                moonRepository.save(weather);
            }
            for (WeatherInfoEntity weather : emptyList) {
                weather.updateMoonRiseSet(moonrise, moonset);
            }
            log.info("[월출·월몰 수집] {} {} : {} ~ {}", date, region.getRegionName(), moonrise, moonset);
        } catch (BusinessException e) {
            // 하루가 실패해도 나머지는 계속 (다음 수집 때 다시 시도)
            log.error("[월출·월몰 수집] {} {} 실패", date, region.getRegionName());
        }
    }

    // 날씨 행이 없는 날짜에 넣을 0시 행
    private WeatherInfoEntity createMidnightWeather(RegionEntity region, LocalDate date) {
        return WeatherInfoEntity.builder()
                .regionId(region.getRegionId())
                .targetAt(date.atStartOfDay())
                .build();
    }

    // 달이 뜨거나 지지 않는 날은 하나만 null 이므로, 둘 중 하나라도 있으면 채워진 행
    private boolean hasMoonRiseSet(WeatherInfoEntity weather) {
        return weather.getMoonrise() != null || weather.getMoonset() != null;
    }

    // "2112  " 를 시각으로 변환, 가이드 문서의 "211256" 형식도 허용 (달이 뜨거나 지지 않는 날의 "----" 는 null)
    private LocalTime toLocalTime(String value) {
        if (value == null || !value.trim().matches("([01]\\d|2[0-3])[0-5]\\d([0-5]\\d)?")) {
            return null;
        }
        return LocalTime.parse(value.trim(), TIME_FORMATTER);
    }
}
