package starsoverme.domain.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BillingPaymentResponse {
    private String paymentKey;
    private String orderId;
    private String status;
    private int totalAmount;
    private String approvedAt;
}
