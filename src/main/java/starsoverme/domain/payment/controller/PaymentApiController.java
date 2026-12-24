package starsoverme.domain.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.service.PaymentService;

// 작성자 : 조성식, 작성일 : 2026-12-24
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/billing-keys")
public class PaymentApiController {
    private final PaymentService paymentService;

    // 빌링키 발급 + 첫 결제
    @PostMapping
    public ResponseEntity<Void> issueBillingKey(@Valid @RequestBody BillingKeyIssueRequest request) {
        paymentService.subscribe(request);
        return ResponseEntity.ok().build();
    }
}
