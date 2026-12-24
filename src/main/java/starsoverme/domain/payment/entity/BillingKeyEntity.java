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
@Entity // 이 클래스가 DB 테이블과 연결된다고 JPA에 알려 줌
@Table(name = "billing_key") // 연결할 테이블 이름
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA가 쓰는 기본 생성자. 다른 곳에서 빈 객체를 만들지 못하게 막음
public class BillingKeyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 번호는 MySQL의 AUTO_INCREMENT
    private Long billingKeyId;

    private Long userId;
    private String customerKey;      // 토스에서 고객을 구분하는 키
    private String billingKey;       // 자동결제용 키 (민감 정보)
    private String cardCompany;
    private String maskedCardNumber;

    @Column(name = "is_card_active") // 필드명과 컬럼명이 달라서 직접 지정 (팀 규칙: 필드에는 is를 안 붙임)
    private boolean cardActive;      // 지금 사용하는 카드인지

    private LocalDateTime issuedAt;  // 발급 시각

    // 꼭 필요한 값만 받고, 나머지는 안에서 기본값으로 채움
    @Builder
    private BillingKeyEntity(Long userId, String customerKey, String billingKey,
                             String cardCompany, String maskedCardNumber) {
        this.userId = userId;
        this.customerKey = customerKey;
        this.billingKey = billingKey;
        this.cardCompany = cardCompany;
        this.maskedCardNumber = maskedCardNumber;
        this.cardActive = true;              // 방금 등록한 카드는 사용 중
        this.issuedAt = LocalDateTime.now();
    }
}