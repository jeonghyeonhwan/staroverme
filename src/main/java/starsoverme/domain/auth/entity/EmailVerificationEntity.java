package starsoverme.domain.auth.entity;
// 작성자 : 박도영, 작성일 : 2026-12-28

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

// 회원가입 이메일 인증 (이메일당 1건, 재전송하면 덮어씀)
@Entity
@Table(name = "email_verification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailVerificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long verificationId;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    @Column(nullable = false, length = 6)
    private String code;

    // 인증 전 : 코드 만료 시각, 인증 후 : 가입을 마쳐야 하는 시각
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // 마지막 발송 시각 (재전송 간격 확인용)
    @Column(nullable = false)
    private LocalDateTime sentAt;

    // 코드를 틀린 횟수
    @Column(nullable = false)
    private int failCount;

    @Column(name = "is_verified", nullable = false)
    private boolean verified;

    @Builder
    private EmailVerificationEntity(String email) {
        this.email = email;
    }

    // 새 코드 발급 : 이전 코드와 인증 상태는 초기화
    public void issueCode(String code, LocalDateTime sentAt, LocalDateTime expiresAt) {
        this.code = code;
        this.sentAt = sentAt;
        this.expiresAt = expiresAt;
        this.failCount = 0;
        this.verified = false;
    }

    public void increaseFailCount() {
        this.failCount++;
    }

    public void verify(LocalDateTime expiresAt) {
        this.verified = true;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
