package starsoverme.domain.auth.entity;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EmailVerificationEntityTest {

    @Test
    @DisplayName("재발급 : 새 코드로 바뀌고 실패 횟수와 인증 상태가 초기화된다")
    void issueCodeAgain() {
        LocalDateTime now = LocalDateTime.now();
        EmailVerificationEntity verification = EmailVerificationEntity.builder().email("star@test.com").build();
        verification.issueCode("111111", now, now.plusMinutes(5));
        verification.increaseFailCount();
        verification.verify(now.plusMinutes(30));

        verification.issueCode("222222", now.plusMinutes(1), now.plusMinutes(6));

        assertThat(verification.getCode()).isEqualTo("222222");
        assertThat(verification.getSentAt()).isEqualTo(now.plusMinutes(1));
        assertThat(verification.getExpiresAt()).isEqualTo(now.plusMinutes(6));
        assertThat(verification.getFailCount()).isZero();
        assertThat(verification.isVerified()).isFalse();
    }

    @Test
    @DisplayName("인증 완료 : 만료 시각이 가입 기한으로 바뀐다")
    void verify() {
        LocalDateTime now = LocalDateTime.now();
        EmailVerificationEntity verification = EmailVerificationEntity.builder().email("star@test.com").build();
        verification.issueCode("111111", now.minusMinutes(10), now.minusMinutes(5));
        assertThat(verification.isExpired()).isTrue();

        verification.verify(now.plusMinutes(30));

        assertThat(verification.isVerified()).isTrue();
        assertThat(verification.isExpired()).isFalse();
    }
}
