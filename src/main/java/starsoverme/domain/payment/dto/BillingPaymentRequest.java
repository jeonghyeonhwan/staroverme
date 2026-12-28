package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Getter
@Builder
public class BillingPaymentRequest {
    private String customerKey;
    private int amount;
    private String orderId;
    private String orderName;
}
