package starsoverme.domain.spot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;
import starsoverme.domain.spot.service.ObservationSpotService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.Map;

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

    // 없는 관측지 등은 JSON 대신 안내 화면으로 표시
    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        return new ModelAndView("spot/error", Map.of("message", errorCode.getMessage()), errorCode.getStatus());
    }
}