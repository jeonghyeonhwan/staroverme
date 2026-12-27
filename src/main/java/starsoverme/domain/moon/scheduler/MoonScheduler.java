package starsoverme.domain.moon.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.moon.service.MoonService;

@Component
@RequiredArgsConstructor
public class MoonScheduler {

    private final MoonService moonService;

    // 매일 새벽 3시에 월령 수집 (일주일치, 빈 날짜만 / 2시 20분 날씨 수집 이후)
    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Seoul")
    public void collectMoonAge() {
        moonService.collectMoonAge();
    }

    // 매일 새벽 3시 5분에 월출, 월몰 수집 (일주일치, 빈 날짜만)
    @Scheduled(cron = "0 5 3 * * *", zone = "Asia/Seoul")
    public void collectMoonRiseSet() {
        moonService.collectMoonRiseSet();
    }
}