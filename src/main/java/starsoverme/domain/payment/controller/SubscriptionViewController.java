package starsoverme.domain.payment.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.payment.service.PaymentService;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Controller
public class SubscriptionViewController {

    // 토스 카드 등록창을 열 때 쓰는 키
    @Value("${toss.client-key}")
    private String tossClientKey;

    // 구독 안내 화면 비회원도 볼 수 있어서 로그인 확인을 하지 않음
    @GetMapping({"/subscription", "/subscription/success", "/subscription/fail"})
    public String subscription(Model model) {

        model.addAttribute("price", PaymentService.MONTHLY_PRICE);
        model.addAttribute("tossClientKey", tossClientKey);

        return "payment/subscription";
    }

    // 결제 내역·구독 관리 화면
    // 내 정보를 보는 화면이라, 로그인하지 않았으면 로그인 화면으로 보냄 (로그인하면 이 화면으로 돌아옴)
    @GetMapping("/mypage/subscription")
    public String mySubscription(@AuthenticationPrincipal Long userId) {
        if (userId == null) {
            return "redirect:/login?redirect=/mypage/subscription";
        }
        return "payment/my-subscription"; // templates/payment/my-subscription.html
    }
}
