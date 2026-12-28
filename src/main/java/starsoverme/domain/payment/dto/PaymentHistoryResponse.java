package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;
import starsoverme.domain.payment.entity.PaymentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 작성자 : 조성식, 작성일 : 2026-12-25
// 결제 내역 한 줄을 화면에 알려 주는 DTO
@Getter
@Builder
public class PaymentHistoryResponse {
    private Long paymentId;
    private String description;
    private int amount;
    private String method;
    private PaymentStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime paidAt;
    private LocalDate periodStart;
    private LocalDate periodEnd;
}