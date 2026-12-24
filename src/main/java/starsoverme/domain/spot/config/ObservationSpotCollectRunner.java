package starsoverme.domain.spot.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import starsoverme.domain.spot.service.ObservationSpotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ObservationSpotCollectRunner implements ApplicationRunner {

    private final ObservationSpotService observationSpotService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            int savedCount = observationSpotService.collectObservationSpots();
            log.info("관측 명소 수집 완료: {}개", savedCount);
        } catch (Exception e) {
            log.warn("관측 명소 수집 실패", e);
        }
    }
}