package starsoverme.domain.auth.entity;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthEntityTest {

    @Test
    @DisplayName("탈퇴 : 이메일 뒤에 해시 5글자가 붙고 닉네임이 바뀌어 원래 값으로 재가입할 수 있다")
    void withdraw() {
        AuthEntity user = AuthEntity.builder().email("star@test.com").nickname("별지기").build();

        user.withdraw();

        assertThat(user.getStatus()).isEqualTo("WITHDRAWN");
        assertThat(user.getEmail()).matches("star@test\\.com_[0-9a-f]{5}");
        assertThat(user.getNickname()).matches("탈퇴한 회원_[0-9a-f]{5}");
    }

    @Test
    @DisplayName("표시 닉네임 : 탈퇴하면 '탈퇴한 회원', 아니면 원래 닉네임")
    void getDisplayNickname() {
        AuthEntity user = AuthEntity.builder().email("star@test.com").nickname("별지기").build();
        assertThat(user.getDisplayNickname()).isEqualTo("별지기");

        user.withdraw();

        assertThat(user.getDisplayNickname()).isEqualTo("탈퇴한 회원");
    }

    @Test
    @DisplayName("탈퇴 : 이메일이 100자여도 컬럼 길이를 넘지 않는다")
    void withdrawLongEmail() {
        AuthEntity user = AuthEntity.builder().email("a".repeat(91) + "@test.com").build();

        user.withdraw();

        assertThat(user.getEmail()).hasSize(100).matches(".*_[0-9a-f]{5}");
    }
}
