package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-21

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthViewController {

    // SCR-03 로그인 : 이미 로그인한 회원은 메인으로 이동
    // authentication 은 비로그인(익명)이면 null
    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/";
        }
        return "auth/login";
    }

    // SCR-02 회원가입 : 비회원 전용 화면, 로그인 상태면 메인으로 이동
    @GetMapping("/signup")
    public String signup(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/";
        }
        return "auth/signup";
    }
}
