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
@Table(name = "subscription")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long subscriptionId;

    private Long userId;
    private Long billingKeyId; // 결제에 사용할 빌링키 번호 (빌링키 값이 아니라 PK)
    private String planName;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(name = "is_auto_renewal")
    private boolean autoRenewal;

    private LocalDateTime startedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime autoRenewCanceledAt; // 해지 신청 시각 (해지 전에는 null)
    private LocalDateTime renewedAt;           // 자동 갱신 시각 (갱신 전에는 null)

    @Builder
    private SubscriptionEntity(Long userId, Long billingKeyId) {
        LocalDateTime now = LocalDateTime.now();
        this.userId = userId;
        this.billingKeyId = billingKeyId;
        this.planName = "MONTHLY";
        this.status = SubscriptionStatus.ACTIVE;
        this.autoRenewal = true;
        this.startedAt = now;
        this.expiresAt = now.plusMonths(1);
    }

    // 자동 갱신 해지
    // status는 바꾸지 않음 : 만료일까지는 유료 기능을 계속 이용할 수 있어야 함
    public void cancelAutoRenewal() {
        this.autoRenewal = false;                       // 다음 달부터 자동 결제하지 않음
        this.autoRenewCanceledAt = LocalDateTime.now(); // 해지를 신청한 시각
    }

    // 해지 되돌리기 : 자동 갱신을 다시 켬 (만료일은 그대로)
    public void resumeAutoRenewal() {
        this.autoRenewal = true;
        this.autoRenewCanceledAt = null; // 해지한 상태가 아니므로 해지 시각을 지움
    }

    // 구독 만료 처리
    public void expire() {
        this.status = SubscriptionStatus.EXPIRED;
    }

    // 자동 갱신 : 만료일을 한 달 늘림
    public void renew() {
        LocalDateTime now = LocalDateTime.now();
        // 이미 만료일이 지났으면 지금부터 한 달 (서버가 오래 꺼져 있어도 지난 기간까지 결제하지 않게 함)
        LocalDateTime base = expiresAt.isAfter(now) ? expiresAt : now;
        this.expiresAt = base.plusMonths(1);
        this.renewedAt = now;
    }
}
