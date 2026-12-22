package starsoverme.domain.light.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.light.dto.LightPollutionResponse;
import starsoverme.domain.light.service.LightPollutionService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/light-pollution")
public class LightPollutionController {

    private final LightPollutionService lightPollutionService;

    // 외부 API 로 전체 지역 빛공해 값 갱신 (하루 1,000회 제한이라 관리자만) - 정현환
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/collect")
    public List<LightPollutionResponse> collectAll() {
        return lightPollutionService.collectAll();
    }

    @GetMapping
    public List<LightPollutionResponse> getAll() {
        return lightPollutionService.getAll();
    }

    @GetMapping("/{regionId}")
    public LightPollutionResponse getByRegion(@PathVariable Long regionId) {
        return lightPollutionService.getByRegion(regionId);
    }
}
