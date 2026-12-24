package starsoverme.domain.payment.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.payment.service.PaymentService;

@Controller // 데이터(JSON)가 아니라 화면(HTML)을 돌려주는 클래스
public class SubscriptionViewController {

    // 토스 카드 등록창을 열 때 쓰는 키. 브라우저에 공개해도 되는 키 (시크릿 키는 절대 화면에 넘기지 않음)
    @Value("${toss.client-key}")
    private String tossClientKey;

    // 구독 안내 화면 (SCR-13). 비회원도 볼 수 있어서 로그인 확인을 하지 않음
    // success, fail : 토스가 카드 등록 후 돌려보내는 주소. 같은 화면을 열고 JS가 주소를 보고 결과를 처리함
    @GetMapping({"/subscription", "/subscription/success", "/subscription/fail"})
    public String subscription(Model model) {

        model.addAttribute("price", PaymentService.MONTHLY_PRICE); // HTML에서 ${price}로 꺼내 씀
        model.addAttribute("tossClientKey", tossClientKey);        // HTML에서 ${tossClientKey}로 꺼내 씀

        return "payment/subscription"; // templates/payment/subscription.html
    }
}
