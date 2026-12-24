package starsoverme.domain.spot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.spot.dto.ObservationSpotResponse;
import starsoverme.domain.spot.service.ObservationSpotService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/observation-spots")
public class ObservationSpotController {

    private final ObservationSpotService observationSpotService;

    @GetMapping
    public List<ObservationSpotResponse> getObservationSpotList(
            @RequestParam(required = false) Long regionId) {
        return observationSpotService.getObservationSpotList(regionId);
    }

    @PostMapping("/collect")
    public Map<String, Integer> collectObservationSpots() {
        int savedCount = observationSpotService.collectObservationSpots();
        return Map.of("savedCount", savedCount);
    }
}