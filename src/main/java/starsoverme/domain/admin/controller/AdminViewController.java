package starsoverme.domain.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminViewController {

    // 회원 관리 화면
    @GetMapping("/admin/users")
    public String users() {
        return "admin/users";
    }

    // 신고 게시글 관리 화면
    @GetMapping("/admin/reports")
    public String reports() {
        return "admin/reports";
    }

    // API 관리 화면 (스케줄러 작업 직접 실행)
    @GetMapping("/admin/apis")
    public String apis() {
        return "admin/apis";
    }
}
