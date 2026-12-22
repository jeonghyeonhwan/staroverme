package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-21

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthViewController {

    // 메인 홈 대용
    @GetMapping("/auth")
    public String index() {
        return "auth/index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signup(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/";
        }
        return "auth/signup";
    }
}
