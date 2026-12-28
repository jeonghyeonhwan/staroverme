package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuthViewControllerTest {

    private final AuthViewController controller = new AuthViewController();

    @Test
    @DisplayName("비로그인 : 로그인·회원가입 화면을 보여준다")
    void anonymous() {
        assertThat(controller.login(null)).isEqualTo("auth/login");
        assertThat(controller.signup(null)).isEqualTo("auth/signup");
    }

    @Test
    @DisplayName("로그인 상태 : 로그인·회원가입 화면 대신 메인으로 보낸다")
    void authenticated() {
        Authentication user = new UsernamePasswordAuthenticationToken(5L, null, List.of());

        assertThat(controller.login(user)).isEqualTo("redirect:/");
        assertThat(controller.signup(user)).isEqualTo("redirect:/");
    }
}
