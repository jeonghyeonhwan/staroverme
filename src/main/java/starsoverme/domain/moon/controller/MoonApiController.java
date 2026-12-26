package starsoverme.domain.moon.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.moon.service.MoonService;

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
}
