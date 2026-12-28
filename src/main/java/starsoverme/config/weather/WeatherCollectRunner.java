package starsoverme.config.weather;
// 작성자 : 박도영, 작성일 : 2026-12-28

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import starsoverme.domain.astro.service.AstroEventService;
import starsoverme.domain.moon.service.MoonService;
import starsoverme.domain.weather.service.WeatherService;

// 서버를 켤 때 날씨, 월령, 월출·월몰, 천문현상 수집 (이미 있는 값은 API 호출 안 함)
@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherCollectRunner implements ApplicationRunner {

    private final WeatherService weatherService;
    private final MoonService moonService;
    private final AstroEventService astroEventService;

    @Value("${data-go-kr.api-key}")
    private String weatherApiKey;

    @Value("${data-go-kr-moon.api-key}")
    private String moonApiKey;

    @Override
    public void run(ApplicationArguments args) {
        // 1. 날씨 : 달 정보가 시간별 날씨 행에 채워지므로 가장 먼저 수집
        if (weatherApiKey.isBlank()) {
            log.warn("[시작 시 수집] DATA_GO_KR_API_KEY가 없어 날씨 수집을 건너뜁니다.");
        } else {
            collect("날씨", this::collectWeather);
        }

        // 2. 월령, 월출·월몰, 천문현상
        if (moonApiKey.isBlank()) {
            log.warn("[시작 시 수집] DATA_GO_KR_MOON_API_KEY가 없어 월령, 월출·월몰, 천문현상 수집을 건너뜁니다.");
            return;
        }
        collect("월령", moonService::collectMoonAge);
        collect("월출·월몰", moonService::collectMoonRiseSet);
        collect("천문현상", astroEventService::collectAstroEvent);
    }

    // 재시작할 때마다 호출하지 않도록 날씨가 빈 지역이 있을 때만 수집
    private void collectWeather() {
        if (weatherService.hasMissingWeather()) {
            weatherService.collectAll();
        }
    }

    // 하나가 실패해도 서버는 켜지고 나머지도 계속 수집
    private void collect(String name, Runnable task) {
        try {
            task.run();
        } catch (Exception e) {
            log.error("[시작 시 수집] {} 실패", name, e);
        }
    }
}
