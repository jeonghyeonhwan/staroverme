package starsoverme.domain.observation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.observation.dto.ObservationIndexResponse;
import starsoverme.domain.observation.service.ObservationIndexService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/observation-index")
public class ObservationIndexController {

    private final ObservationIndexService observationIndexService;

    // 수동 관측지수 계산 (자동은 스케줄러로 구현)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/calculate")
    public void calculateAll() {
        observationIndexService.calculateAll();
    }

    // 지역 한 곳의 현재 관측지수 조회
    @GetMapping("/{regionId}")
    public ObservationIndexResponse getCurrentIndex(@PathVariable Long regionId) {
        return observationIndexService.getCurrentIndex(regionId);
    }
}
