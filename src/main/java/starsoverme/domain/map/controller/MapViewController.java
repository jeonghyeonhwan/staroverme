package starsoverme.domain.map.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.map.service.MapService;

@Controller
@RequiredArgsConstructor
public class MapViewController {

    private final MapService mapService;

    @Value("${kakao.javascript-key}")
    private String kakaoJavascriptKey;

    // 내 촬영 지도 화면
    @GetMapping("/map")
    public String showMap(Model model) {
        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);
        model.addAttribute("photos", mapService.findAll());
        return "map/main";
    }
}
