package starsoverme.domain.observation.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.observation.service.ObservationIndexService;

@Component
@RequiredArgsConstructor
public class ObservationIndexScheduler {

    private final ObservationIndexService observationIndexService;

    // 날씨 수집(2, 5, 8 ... 23시 20분) 20분 뒤에 관측지수 계산
    @Scheduled(cron = "0 40 2/3 * * *", zone = "Asia/Seoul")
    public void calculateObservationIndex() {
        observationIndexService.calculateAll();
    }
}
