package starsoverme.domain.observation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.light.entity.LightPollutionEntity;
import starsoverme.domain.light.repository.LightPollutionRepository;
import starsoverme.domain.observation.dto.ObservationIndexResponse;
import starsoverme.domain.observation.entity.ObservationIndexEntity;
import starsoverme.domain.observation.repository.ObservationIndexRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;
import starsoverme.domain.weather.repository.WeatherInfoRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

@Slf4j
@Service
@RequiredArgsConstructor
public class ObservationIndexService {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final WeatherInfoRepository weatherInfoRepository;
    private final LightPollutionRepository lightPollutionRepository;
    private final ObservationIndexRepository observationIndexRepository;

    // 현재 시각 이후의 모든 지역 관측지수를 계산해서 저장 (이미 있으면 점수만 갱신)
    @Transactional
    public void calculateAll() {
        LocalDateTime currentHour = LocalDateTime.now(KOREA).truncatedTo(ChronoUnit.HOURS);

        // 1. 지역별 광공해 값
        Map<Long, BigDecimal> lightMap = new HashMap<>();
        for (LightPollutionEntity light : lightPollutionRepository.findAll()) {
            lightMap.put(light.getRegionId(), light.getLightValue());
        }

        // 2. 이미 저장된 관측지수
        Map<IndexKey, ObservationIndexEntity> indexMap = new HashMap<>();
        for (ObservationIndexEntity index :
                observationIndexRepository.findAllByTargetAtGreaterThanEqual(currentHour)) {
            indexMap.put(new IndexKey(index.getRegionId(), index.getTargetAt()), index);
        }

        // 3. 날씨 행마다 계산해서 갱신하거나 새로 저장
        List<ObservationIndexEntity> newList = new ArrayList<>();
        int updateCount = 0;
        int skipCount = 0;
        for (WeatherInfoEntity weather :
                weatherInfoRepository.findAllByTargetAtGreaterThanEqual(currentHour)) {
            OptionalInt score = ObservationIndexCalculator
                    .calculate(weather, lightMap.get(weather.getRegionId()));
            if (score.isEmpty()) {
                skipCount++;
                continue;
            }

            ObservationIndexEntity index = indexMap
                    .get(new IndexKey(weather.getRegionId(), weather.getTargetAt()));
            if (index != null) {
                index.updateScore(score.getAsInt());
                updateCount++;
            } else {
                newList.add(ObservationIndexEntity.builder()
                        .regionId(weather.getRegionId())
                        .targetAt(weather.getTargetAt())
                        .score(score.getAsInt())
                        .build());
            }
        }
        observationIndexRepository.saveAll(newList);

        log.info("[관측지수] 저장 {}건, 갱신 {}건, 데이터 부족으로 제외 {}건",
                newList.size(), updateCount, skipCount);
    }

    // 지역 한 곳의 현재 관측지수 조회
    @Transactional(readOnly = true)
    public ObservationIndexResponse getCurrentIndex(Long regionId) {
        LocalDateTime currentHour = LocalDateTime.now(KOREA).truncatedTo(ChronoUnit.HOURS);

        ObservationIndexEntity index = observationIndexRepository
                .findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(regionId, currentHour)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_OBSERVATION_INDEX));

        return ObservationIndexResponse.builder()
                .regionId(index.getRegionId())
                .targetAt(index.getTargetAt())
                .score(index.getScore())
                .build();
    }

    // 지역 + 시각으로 관측지수를 찾기 위한 키
    private record IndexKey(Long regionId, LocalDateTime targetAt) {
    }
}
