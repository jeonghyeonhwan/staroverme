package starsoverme.domain.payment.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.CustomerKeyResponse;
import starsoverme.domain.payment.service.PaymentService;

// 작성자 : 조성식, 작성일 : 2026-12-24
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/billing-keys")
public class PaymentApiController {
    private final PaymentService paymentService;

    // 빌링키 발급 + 첫 결제
    @PostMapping
    public ResponseEntity<Void> issueBillingKey(
            @Parameter(hidden = true)              // Swagger 화면에 입력칸이 보이지 않게 숨김
            //회원 번호는 브라우저가 보낸 값으로 받지 않음(다른 사람 번호로 바꿔 보낼 수 있기 때문)
            @AuthenticationPrincipal Long userId,  // 로그인 쿠키에서 꺼낸 회원 번호
            @Valid @RequestBody BillingKeyIssueRequest request) {

        paymentService.subscribe(userId, request);
        return ResponseEntity.ok().build();
    }

    // 고객키 받기(고객키가 없으면 새로 저장하므로 GET이 아니라 POST 사용)
    @PostMapping("/customer-key")
    public ResponseEntity<CustomerKeyResponse> getOrCreateCustomerKey(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(paymentService.getOrCreateCustomerKey(userId));
    }
}
