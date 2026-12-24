package starsoverme.domain.spot.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import starsoverme.domain.spot.dto.NearbyPostResponse;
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

    @GetMapping("/{spotId}")
    public ObservationSpotResponse getObservationSpot(@PathVariable Long spotId) {
        return observationSpotService.getObservationSpot(spotId);
    }

    @GetMapping("/{spotId}/nearby-posts")
    public List<NearbyPostResponse> getNearbyPostList(@PathVariable Long spotId) {
        return observationSpotService.getNearbyPostList(spotId);
    }

    @PostMapping("/{spotId}/favorite")
    public Map<String, Boolean> toggleFavoriteSpot(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId,
            @PathVariable Long spotId) {
        boolean favorite = observationSpotService.toggleFavoriteSpot(userId, spotId);
        return Map.of("favorite", favorite);
    }
}