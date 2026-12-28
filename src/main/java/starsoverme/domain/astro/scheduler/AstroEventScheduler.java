package starsoverme.domain.astro.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.astro.service.AstroEventService;

@Component
@RequiredArgsConstructor
public class AstroEventScheduler {

    private final AstroEventService astroEventService;

    // 매주 월요일 새벽 3시 10분에 천문현상 수집 (올해와 내년, 빈 달만 / 월출·월몰 수집 이후)
    @Scheduled(cron = "0 10 3 * * MON", zone = "Asia/Seoul")
    public void collectAstroEvent() {
        astroEventService.collectAstroEvent();
    }

    // 매일 낮 12시에 7일 뒤, 1일 뒤 천문현상 알림
    @Scheduled(cron = "0 0 12 * * *", zone = "Asia/Seoul")
    public void sendAstroAlarm() {
        astroEventService.sendAlarm();
    }
}
