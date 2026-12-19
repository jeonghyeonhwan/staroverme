package starsoverme.domain.map.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MapController {

    private final String kakaoJavascriptKey;

    public MapController(@Value("${kakao.javascript-key}") String kakaoJavascriptKey){
        this.kakaoJavascriptKey = kakaoJavascriptKey;
    }

    @GetMapping("/map")
    public String showMap(Model model){

        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);

        return "map/main";
    }

}
