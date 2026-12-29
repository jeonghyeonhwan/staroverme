package starsoverme.domain.map.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MapViewController {

    @GetMapping("/map")
    public String showMap(@AuthenticationPrincipal Long userId) {
        return userId == null ? "redirect:/login?redirect=/map" : "map/main";
    }

    @GetMapping("/map/{ownerId:\\d+}")
    public String showSharedMap(@AuthenticationPrincipal Long userId, @PathVariable Long ownerId) {
        if (userId == null) return "redirect:/login?redirect=/map/" + ownerId;
        return userId.equals(ownerId) ? "redirect:/map" : "map/main";
    }
}
