package starsoverme.domain.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Long subscriptionId; // 구독 번호 (첫 결제가 실패하면 구독이 없어서 null)
    private Long userId;
    private String orderId;      // 주문번호 (우리 서버가 생성)
    private String paymentKey;   // 토스 결제 번호 (성공해야 생김)
    private String description;
    private int amount;
    private String method;       // 결제 방식

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private String failCode;     // 실패 코드 (성공하면 null)
    private String failMessage;  // 실패 사유 (성공하면 null)

    @Column(name = "is_auto_renewal")
    private boolean autoRenewal; // 첫 결제는 false, 매달 자동결제는 true

    private LocalDateTime requestedAt;
    private LocalDateTime paidAt;      // 승인된 시각 (성공하기 전에는 null)

    @Builder
    private PaymentEntity(Long userId, String orderId, String description, int amount, boolean autoRenewal) {
        this.userId = userId;
        this.orderId = orderId;
        this.description = description;
        this.amount = amount;
        this.autoRenewal = autoRenewal;
        this.method = "CARD";               // 카드 결제만 지원
        this.status = PaymentStatus.READY;  // 아직 결과를 모르는 상태
        this.requestedAt = LocalDateTime.now();
    }

    // 결제 성공 처리
    public void complete(Long subscriptionId, String paymentKey, LocalDateTime paidAt) {
        this.subscriptionId = subscriptionId;
        this.paymentKey = paymentKey;
        this.paidAt = paidAt;
        this.status = PaymentStatus.DONE;
    }

    // 결제 실패 처리
    public void fail(String failCode, String failMessage) {
        this.failCode = failCode;
        this.failMessage = failMessage;
        this.status = PaymentStatus.FAILED;
    }
}