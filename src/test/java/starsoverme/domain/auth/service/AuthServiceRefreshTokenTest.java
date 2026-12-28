package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-28

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.entity.TokenEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.auth.repository.RefreshTokenRepository;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

// 리프레시 토큰 발급과 삭제 검증
@ExtendWith(MockitoExtension.class)
class AuthServiceRefreshTokenTest {

    private static final String TEST_SECRET = "test-secret-key-for-auth-unit-test-only";
    private static final long REFRESH_EXPIRATION = Duration.ofDays(14).toMillis();

    @Mock
    AuthRepository authRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    RefreshTokenRepository refreshTokenRepository;

    @Mock
    EmailVerificationService emailVerificationService;

    JwtUtil jwtUtil;
    AuthServiceImpl authService;

    // 발급한 토큰의 내용까지 확인하려고 JwtUtil 은 진짜 객체를 사용
    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(TEST_SECRET, Duration.ofHours(1).toMillis(), REFRESH_EXPIRATION);
        authService = new AuthServiceImpl(
                authRepository, passwordEncoder, jwtUtil, refreshTokenRepository, emailVerificationService);
    }

    @Test
    @DisplayName("발급 : 토큰을 반환하고 같은 값과 만료일을 DB 에 저장한다")
    void issueRefreshToken() {
        AuthEntity user = mock(AuthEntity.class);
        given(user.getUserId()).willReturn(5L);

        String token = authService.issueRefreshToken(user);

        Claims claims = jwtUtil.validateToken(token, "refresh");
        assertThat(claims.getSubject()).isEqualTo("5");

        ArgumentCaptor<TokenEntity> saved = ArgumentCaptor.forClass(TokenEntity.class);
        verify(refreshTokenRepository).save(saved.capture());
        assertThat(saved.getValue().getTokenValue()).isEqualTo(token);
        assertThat(saved.getValue().getUser()).isSameAs(user);
        assertThat(saved.getValue().getIssuedAt()).isEqualTo(claims.getIssuedAt());
        assertThat(saved.getValue().getExpiresAt()).isEqualTo(claims.getExpiration());
    }

    @Test
    @DisplayName("삭제 : 전달받은 토큰을 DB 에서 지운다")
    void deleteRefreshToken() {
        authService.deleteRefreshToken("refresh-token");

        verify(refreshTokenRepository).deleteByTokenValue("refresh-token");
    }

    @Test
    @DisplayName("삭제 : 토큰이 없으면 DB 에 가지 않는다")
    void deleteRefreshTokenNull() {
        authService.deleteRefreshToken(null);

        verifyNoInteractions(refreshTokenRepository);
    }
}
