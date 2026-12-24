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

    @Enumerated(EnumType.STRING) // enum 값을 DB에 이름 그대로, 글자로 저장(예: ACTIVE), JPA에 알려 주는 어노테이션
    private SubscriptionStatus status;

    @Column(name = "is_auto_renewal")
    private boolean autoRenewal;               // 다음 달에 자동으로 결제할지

    private LocalDateTime startedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime autoRenewCanceledAt; // 해지 신청 시각 (해지 전에는 null)
    private LocalDateTime renewedAt;           // 자동 갱신 시각 (갱신 전에는 null)

    @Builder
    private SubscriptionEntity(Long userId, Long billingKeyId) {
        LocalDateTime now = LocalDateTime.now(); // 시작과 만료를 같은 시각 기준으로 계산하려고 변수에 담음
        this.userId = userId;
        this.billingKeyId = billingKeyId;
        this.planName = "MONTHLY";               // 현재 상품이 월 구독 하나뿐이라 고정
        this.status = SubscriptionStatus.ACTIVE;
        this.autoRenewal = true;
        this.startedAt = now;
        this.expiresAt = now.plusMonths(1);      // 한 달 뒤 만료
    }
}
