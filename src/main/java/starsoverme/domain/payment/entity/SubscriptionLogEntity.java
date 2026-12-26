package starsoverme.domain.payment.entity;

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

// 작성자 : 조성식, 작성일 : 2026-12-26
// 구독 이력. 한 번 저장하면 바꾸지 않으므로 수정 메서드가 없음
@Entity
@Table(name = "subscription_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubscriptionLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logId;

    private Long userId;
    private Long subscriptionId;
    private Long paymentId; // 결제 이력(PAY, RENEW)일 때만 있음

    @Enumerated(EnumType.STRING)
    private SubscriptionLogType logType;

    private String detail;
    private LocalDateTime createdAt;

    @Builder
    private SubscriptionLogEntity(Long userId, Long subscriptionId, Long paymentId,
                                  SubscriptionLogType logType, String detail) {
        this.userId = userId;
        this.subscriptionId = subscriptionId;
        this.paymentId = paymentId;
        this.logType = logType;
        this.detail = detail;
        this.createdAt = LocalDateTime.now();
    }
}