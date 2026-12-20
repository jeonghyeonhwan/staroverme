package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-19

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthViewController {
    @GetMapping("/auth")
    public String auth() {
        return "auth/index";
    }
}
