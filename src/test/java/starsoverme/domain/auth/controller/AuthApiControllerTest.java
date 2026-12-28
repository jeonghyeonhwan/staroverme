package starsoverme.domain.auth.controller;
// 작성자 : 박도영, 작성일 : 2026-12-28

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.auth.service.EmailVerificationService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;
import starsoverme.exceptions.GlobalExceptionHandler;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 서버와 DB 없이 컨트롤러만 띄워 요청·응답(상태 코드, 쿠키, 에러 형식) 검증
@ExtendWith(MockitoExtension.class)
class AuthApiControllerTest {

    private static final String TEST_SECRET = "test-secret-key-for-auth-unit-test-only";
    private static final int ACCESS_SECONDS = 3600;
    private static final int REFRESH_SECONDS = 1209600;

    @Mock
    AuthService authService;

    @Mock
    EmailVerificationService emailVerificationService;

    JwtUtil jwtUtil;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(TEST_SECRET,
                Duration.ofSeconds(ACCESS_SECONDS).toMillis(),
                Duration.ofSeconds(REFRESH_SECONDS).toMillis());
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthApiController(authService, jwtUtil, emailVerificationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ===================== 로그인 =====================

    @Test
    @DisplayName("로그인 : 토큰 2개를 HttpOnly 쿠키로 내려주고, 응답에 비밀번호는 없다")
    void login() throws Exception {
        AuthEntity user = mock(AuthEntity.class);
        given(user.getUserId()).willReturn(5L);
        given(user.getEmail()).willReturn("star@test.com");
        given(user.getNickname()).willReturn("별지기");
        given(user.getRole()).willReturn("ADMIN");
        given(user.getStatus()).willReturn("ACTIVE");
        given(authService.validateUser(any())).willReturn(user);
        given(authService.issueRefreshToken(user)).willReturn("refresh-token");

        String accessToken = postJson("/api/login", """
                {"email": "star@test.com", "password": "star1234"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("star@test.com"))
                .andExpect(jsonPath("$.nickname").value("별지기"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(cookie().httpOnly("accessToken", true))
                .andExpect(cookie().maxAge("accessToken", ACCESS_SECONDS))
                .andExpect(cookie().value("refreshToken", "refresh-token"))
                .andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().maxAge("refreshToken", REFRESH_SECONDS))
                .andReturn().getResponse().getCookie("accessToken").getValue();

        // 쿠키에 담긴 토큰의 회원 번호와 등급 확인
        var claims = jwtUtil.validateToken(accessToken, "access");
        assertThat(claims.getSubject()).isEqualTo("5");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("로그인 : 회원 검증에 실패하면 에러 코드를 반환하고 쿠키를 주지 않는다")
    void loginFailed() throws Exception {
        given(authService.validateUser(any())).willThrow(new BusinessException(ErrorCode.BAD_PASSWORD));

        postJson("/api/login", """
                {"email": "star@test.com", "password": "wrong1234"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.BAD_PASSWORD.getCode()))
                .andExpect(cookie().doesNotExist("accessToken"))
                .andExpect(cookie().doesNotExist("refreshToken"));
        verify(authService, never()).issueRefreshToken(any());
    }

    @Test
    @DisplayName("로그인 : 이메일 형식이 틀리면 서비스를 부르지 않고 400")
    void loginInvalidInput() throws Exception {
        postJson("/api/login", """
                {"email": "star", "password": "star1234"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.INVALID_INPUT.getCode()))
                .andExpect(jsonPath("$.message").value("이메일 형식이 올바르지 않습니다."));
        verifyNoInteractions(authService);
    }

    // ===================== 로그아웃 =====================

    @Test
    @DisplayName("로그아웃 : DB 의 리프레시 토큰을 지우고 쿠키 2개를 만료시킨다")
    void logout() throws Exception {
        List<String> cookies = mockMvc.perform(post("/api/logout")
                        .cookie(new Cookie("refreshToken", "refresh-token")))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("accessToken", 0))
                .andExpect(cookie().maxAge("refreshToken", 0))
                .andReturn().getResponse().getHeaders(HttpHeaders.SET_COOKIE);

        assertThat(cookies).hasSize(2);
        verify(authService).deleteRefreshToken("refresh-token");
    }

    @Test
    @DisplayName("로그아웃 : 리프레시 토큰 쿠키가 없어도 성공한다")
    void logoutWithoutCookie() throws Exception {
        mockMvc.perform(post("/api/logout"))
                .andExpect(status().isNoContent());

        verify(authService).deleteRefreshToken(null);
    }

    // ===================== 회원가입 =====================

    @Test
    @DisplayName("회원가입 : 성공하면 201 과 회원 정보를 반환한다")
    void signup() throws Exception {
        given(authService.createUser(any())).willReturn(AuthRegisterResponse.builder()
                .userId(5L).email("star@test.com").nickname("별지기").build());

        postJson("/api/users", """
                {"email": "star@test.com", "password": "star1234", "nickname": "별지기"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(5))
                .andExpect(jsonPath("$.email").value("star@test.com"))
                .andExpect(jsonPath("$.nickname").value("별지기"));
    }

    @Test
    @DisplayName("회원가입 : 이메일이 중복이면 409")
    void signupDuplicateEmail() throws Exception {
        given(authService.createUser(any())).willThrow(new BusinessException(ErrorCode.DUPLICATE_EMAIL));

        postJson("/api/users", """
                {"email": "star@test.com", "password": "star1234", "nickname": "별지기"}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(ErrorCode.DUPLICATE_EMAIL.getCode()));
    }

    // ===================== 이메일 인증 =====================

    @Test
    @DisplayName("인증 코드 발송 : 성공하면 204")
    void sendEmailCode() throws Exception {
        postJson("/api/email-verifications", """
                {"email": "star@test.com"}
                """)
                .andExpect(status().isNoContent());

        verify(emailVerificationService).sendCode("star@test.com");
    }

    @Test
    @DisplayName("인증 코드 확인 : 성공하면 204")
    void confirmEmailCode() throws Exception {
        postJson("/api/email-verifications/confirm", """
                {"email": "star@test.com", "code": "012345"}
                """)
                .andExpect(status().isNoContent());

        verify(emailVerificationService).confirmCode("star@test.com", "012345");
    }

    @Test
    @DisplayName("인증 코드 확인 : 여러 번 틀리면 429")
    void confirmEmailCodeFailLimit() throws Exception {
        willThrow(new BusinessException(ErrorCode.VERIFICATION_FAIL_LIMIT))
                .given(emailVerificationService).confirmCode("star@test.com", "012345");

        postJson("/api/email-verifications/confirm", """
                {"email": "star@test.com", "code": "012345"}
                """)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value(ErrorCode.VERIFICATION_FAIL_LIMIT.getCode()));
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
