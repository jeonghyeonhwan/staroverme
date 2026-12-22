package starsoverme.domain.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminViewController {

    // SCR-17 신고 게시글 관리 화면
    @GetMapping("/admin/reports")
    public String reports() {
        return "admin/reports";
    }
}
