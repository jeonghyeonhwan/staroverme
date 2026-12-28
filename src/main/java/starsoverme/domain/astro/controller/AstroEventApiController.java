package starsoverme.domain.astro.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.astro.service.AstroEventService;

/**
 * 수집 주기: 1회/1주
 * 수집량: 올해와 내년 중 DB에 값이 없는 달
 * 주의) 천문현상 데이터는 연 1회 업데이트 되므로, 내년 데이터는 공개된 뒤에 채워진다.
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/astro-events")
public class AstroEventApiController {

    private final AstroEventService astroEventService;

    // 수동 천문현상 수집 API (자동은 스케줄러로 구현)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/collect")
    public void collectAstroEvent() {
        astroEventService.collectAstroEvent();
    }

    // 수동 천문현상 알림 API (자동은 스케줄러로 구현, 호출할 때마다 알림이 발송됨)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/alarm")
    public void sendAlarm() {
        astroEventService.sendAlarm();
    }
}
