package starsoverme.domain.weather.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.weather.service.WeatherService;

@Component
@RequiredArgsConstructor
public class WeatherScheduler {

    private final WeatherService weatherService;

    // 매일 2, 5, 8, 11, 14, 17, 20, 23시 20분에 날씨 수집 (기상청 발표 직후)
    @Scheduled(cron = "0 20 2/3 * * *", zone = "Asia/Seoul")
    public void collectWeather() {
        weatherService.collectAll();
    }
}