package starsoverme.domain.weather.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.weather.dto.WeatherResponse;
import starsoverme.domain.weather.service.WeatherService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    // 전체 지역 날씨 수집 (관리자만)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/collect")
    public void collectAll() {
        weatherService.collectAll();
    }

    // 지역 한 곳의 현재 날씨 조회
    @GetMapping("/{regionId}")
    public WeatherResponse getCurrentWeather(@PathVariable Long regionId) {
        return weatherService.getCurrentWeather(regionId);
    }
}