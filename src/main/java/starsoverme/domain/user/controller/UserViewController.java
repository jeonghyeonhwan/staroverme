package starsoverme.domain.user.controller;
// 작성자 : 박도영, 작성일 : 2026-12-23

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserViewController {

    // 마이페이지 : 비회원은 로그인 화면으로 이동하고, 로그인하면 다시 돌아옴
    @GetMapping("/mypage")
    public String mypage(@AuthenticationPrincipal Long loginUserId) {
        if (loginUserId == null) {
            return "redirect:/login?redirect=/mypage";
        }
        return "user/mypage";
    }
}
