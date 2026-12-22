package starsoverme.domain.map.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.map.service.MapService;

@Controller
public class MapController {

    private final String kakaoJavascriptKey;
    private final MapService mapService;

    public MapController(@Value("${kakao.javascript-key}") String kakaoJavascriptKey, MapService mapService){
        this.mapService = mapService;
        this.kakaoJavascriptKey = kakaoJavascriptKey;
    }


    @GetMapping("/map")
    public String showMap(Model model){

        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);

        // Thymeleaf에 사진 목록 전달
        model.addAttribute("photos", mapService.findAll());

        return "map/main";
    }

}
