package starsoverme.domain.spot.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import starsoverme.domain.spot.service.ObservationSpotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ObservationSpotCollectRunner implements ApplicationRunner {

    private final ObservationSpotService observationSpotService;

    @Value("${tour-api.service-key}")
    private String serviceKey;

    @Override
    public void run(ApplicationArguments args) {
        if (serviceKey.isBlank()) {
            log.warn("TOUR_API_KEY가 없어 관측 명소 자동 수집을 건너뜁니다.");
            return;
        }
        try {
            int savedCount = observationSpotService.collectObservationSpots();
            log.info("관측 명소 수집 완료: {}개", savedCount);
        } catch (Exception e) {
            log.warn("관측 명소 수집 실패", e);
        }
    }
}
