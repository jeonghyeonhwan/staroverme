package starsoverme.domain.moon.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.moon.service.MoonService;

/**
 * 수집 주기: 1회/1일
 * 수집량: 7일치/1회
 * 만약 DB' weather_info 테이블에 값이 없을 경우, 해당 날짜의 00:00:00 에만 값을 채운다.
 * null 인 경우: 약 한 달에 한 번 월출 또는 월몰이 없는 경우가 생긴다.
 * 주의) 월령데이터는 '1년치 데이터를 연 1회' 업데이트 하므로, 다음 년도(2027) 데이터를 미리 얻을 수 없다.
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/moon")
public class MoonApiController {

    private final MoonService moonService;

    // 수동 월령 수집 API (자동은 스케줄러로 구현)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/collect")
    public void collectMoonAge() {
        moonService.collectMoonAge();
    }

    // 수동 월출, 월몰 수집 API (자동은 스케줄러로 구현)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/rise-set/collect")
    public void collectMoonRiseSet() {
        moonService.collectMoonRiseSet();
    }
}
