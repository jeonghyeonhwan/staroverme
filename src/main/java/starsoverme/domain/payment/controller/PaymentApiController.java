package starsoverme.domain.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/billing-keys")
public class PaymentApiController {
    private final TossPaymentClient tossPaymentClient;

    @PostMapping
    public ResponseEntity<Void> issueBillingKey(@Valid @RequestBody BillingKeyIssueRequest request) {
        tossPaymentClient.issueBillingKey(request);
        return ResponseEntity.ok().build();
    }
}
