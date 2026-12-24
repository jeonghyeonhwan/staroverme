package starsoverme.domain.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
// 빌링키가 들어 있으므로 @ToString은 절대 붙이지 않는다 (로그에 찍힐 수 있음)
@Entity
@Table(name = "billing_key") // 연결할 테이블 이름
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BillingKeyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billingKeyId;

    private Long userId;
    private String customerKey;      // 토스에서 고객을 구분하는 키
    private String billingKey;       // 자동결제용 키 (민감 정보)
    private String cardCompany;
    private String maskedCardNumber;

    @Column(name = "is_card_active")
    private boolean cardActive;

    private LocalDateTime issuedAt;

    @Builder
    private BillingKeyEntity(Long userId, String customerKey, String billingKey,
                             String cardCompany, String maskedCardNumber) {
        this.userId = userId;
        this.customerKey = customerKey;
        this.billingKey = billingKey;
        this.cardCompany = cardCompany;
        this.maskedCardNumber = maskedCardNumber;
        this.cardActive = true;
        this.issuedAt = LocalDateTime.now();
    }
}