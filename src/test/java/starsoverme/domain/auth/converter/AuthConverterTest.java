package starsoverme.domain.auth.converter;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsoverme.domain.auth.dto.AuthLoginResponse;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.entity.AuthEntity;

import static org.assertj.core.api.Assertions.assertThat;

class AuthConverterTest {

    @Test
    @DisplayName("가입 요청 → 회원 : 입력값을 옮기고 무료·정상 회원으로 시작한다")
    void toEntity() {
        AuthEntity user = AuthConverter.toEntity(
                new AuthRegisterRequest("star@test.com", "star1234", "별지기"));

        assertThat(user.getEmail()).isEqualTo("star@test.com");
        assertThat(user.getPassword()).isEqualTo("star1234");
        assertThat(user.getNickname()).isEqualTo("별지기");
        assertThat(user.getRole()).isEqualTo("FREE");
        assertThat(user.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("회원 → 로그인 응답 : 등급과 상태, 정지 사유를 담는다")
    void toLoginRespDto() {
        AuthEntity user = AuthEntity.builder().email("star@test.com").nickname("별지기").build();
        user.changeRole("PREMIUM");
        user.changeStatus("SUSPENDED", "광고 게시글");

        AuthLoginResponse response = AuthConverter.toLoginRespDto(user);

        assertThat(response.getEmail()).isEqualTo("star@test.com");
        assertThat(response.getNickname()).isEqualTo("별지기");
        assertThat(response.getRole()).isEqualTo("PREMIUM");
        assertThat(response.getStatus()).isEqualTo("SUSPENDED");
        assertThat(response.getSuspendReason()).isEqualTo("광고 게시글");
    }
}
