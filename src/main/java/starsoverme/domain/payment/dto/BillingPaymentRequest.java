package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BillingPaymentRequest {
    private String customerKey;
    private int amount;
    private String orderId;
    private String orderName;
}
