package starsoverme.domain.payment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.payment.service.PaymentService;

@Controller // 데이터(JSON)가 아니라 화면(HTML)을 돌려주는 클래스
public class SubscriptionViewController {

    // 구독 안내 화면 (SCR-13). 비회원도 볼 수 있어서 로그인 확인을 하지 않음
    @GetMapping("/subscription")
    public String subscription(Model model) {
        model.addAttribute("price", PaymentService.MONTHLY_PRICE); // HTML에서 ${price}로 꺼내 씀
        return "payment/subscription"; // templates/payment/subscription.html
    }
}
