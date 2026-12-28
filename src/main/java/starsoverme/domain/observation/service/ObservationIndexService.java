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
    private final SpotAlarmService spotAlarmService;

    // 현재 시각 이후의 모든 지역 관측지수를 계산해서 저장 (이미 있으면 점수만 갱신)
    @Transactional
    public void calculateAll() {
        LocalDateTime now = LocalDateTime.now(KOREA);
        LocalDateTime currentHour = now.truncatedTo(ChronoUnit.HOURS);

        Map<Long, BigDecimal> lightMap = new HashMap<>();
        for (LightPollutionEntity light : lightPollutionRepository.findAll()) {
            lightMap.put(light.getRegionId(), light.getLightValue());
        }

        Map<IndexKey, ObservationIndexEntity> indexMap = new HashMap<>();
        for (ObservationIndexEntity index :
                observationIndexRepository.findAllByTargetAtGreaterThanEqual(currentHour)) {
            indexMap.put(new IndexKey(index.getRegionId(), index.getTargetAt()), index);
        }

        List<ObservationIndexEntity> newList = new ArrayList<>();
        List<ObservationIndexEntity> updateList = new ArrayList<>();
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
                updateList.add(index);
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
                newList.size(), updateList.size(), skipCount);

        // 갱신된 점수도 알림 대상에 포함
        List<ObservationIndexEntity> indexList = new ArrayList<>(newList);
        indexList.addAll(updateList);
        spotAlarmService.sendCurrentAlarm(indexList, now);
    }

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

    private record IndexKey(Long regionId, LocalDateTime targetAt) {
    }
}
