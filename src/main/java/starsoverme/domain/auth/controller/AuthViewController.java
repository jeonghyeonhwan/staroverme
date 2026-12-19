package starsoverme.domain.auth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthViewController {
    @GetMapping("/auth")
    public String auth() {
        return "auth/index";
    }
}
