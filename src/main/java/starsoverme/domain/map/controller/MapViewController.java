package starsoverme.domain.map.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import starsoverme.domain.map.service.MapService;

@Controller
@RequiredArgsConstructor
public class MapViewController {

    private final MapService mapService;

    // 내 촬영 지도 : 무료 회원은 구독 화면으로 이동
    @GetMapping("/map")
    public String showMap(@AuthenticationPrincipal Long userId) {
        if (userId == null) return "redirect:/login?redirect=/map";
        return mapService.canUseArchive(userId) ? "map/main" : "redirect:/subscription";
    }

    @GetMapping("/map/{ownerId:\\d+}")
    public String showSharedMap(@AuthenticationPrincipal Long userId, @PathVariable Long ownerId) {
        if (userId == null) return "redirect:/login?redirect=/map/" + ownerId;
        return userId.equals(ownerId) ? "redirect:/map" : "map/main";
    }
}
