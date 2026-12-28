package starsoverme.domain.spot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import starsoverme.domain.spot.service.ObservationSpotService;

@Controller
@RequiredArgsConstructor
public class ObservationSpotViewController {

    private final ObservationSpotService observationSpotService;

    @GetMapping("/spots/{spotId}")
    public String observationSpotDetail(@PathVariable Long spotId, Model model,
                                        @AuthenticationPrincipal Long userId) {
        model.addAttribute("favorite", observationSpotService.isFavorite(userId, spotId));
        model.addAttribute("spot", observationSpotService.getObservationSpot(spotId));
        return "spot/detail";
    }

    @GetMapping("/spots")
    public String observationSpotList() {
        return "spot/list";
    }
}