package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.BillingKeyIssueResponse;
import starsoverme.domain.payment.dto.BillingPaymentRequest;

import java.util.UUID;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Service
@RequiredArgsConstructor
public class PaymentService {
    private static final int MONTHLY_PRICE = 4900;

    private final TossPaymentClient tossPaymentClient;

    // 빌링키 발급 후 첫 결제
    public void subscribe(BillingKeyIssueRequest request) {
        BillingKeyIssueResponse billing = tossPaymentClient.issueBillingKey(request);

        BillingPaymentRequest paymentRequest = BillingPaymentRequest.builder()
                .customerKey(billing.getCustomerKey())
                .amount(MONTHLY_PRICE)
                .orderId(UUID.randomUUID().toString())
                .orderName("Stars Over Me 월 구독")
                .build();

        tossPaymentClient.payWithBillingKey(billing.getBillingKey(), paymentRequest);
    }
}
