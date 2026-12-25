package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;
import starsoverme.domain.payment.entity.PaymentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 작성자 : 조성식, 작성일 : 2026-12-25
// 결제 내역 한 줄을 화면에 알려 주는 DTO
// paymentKey, orderId는 화면에 필요 없는 값이라 넣지 않음
@Getter
@Builder
public class PaymentHistoryResponse {
    private Long paymentId;
    private String description;
    private int amount;
    private String method;
    private PaymentStatus status;
    private LocalDateTime requestedAt; // 결제를 요청한 시각 (항상 있음)
    private LocalDateTime paidAt;      // 결제가 승인된 시각 (실패하면 null)
    private LocalDate periodStart;     // 이용 시작일 (실패하면 null)
    private LocalDate periodEnd;       // 이용 마지막 날 (실패하면 null)
}