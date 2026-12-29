package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-28

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// 요청 DTO 의 입력값 규칙 검증
class AuthRequestValidationTest {

    private static final String EMAIL = "star@test.com";
    private static final String PASSWORD = "star1234";
    private static final String NICKNAME = "별지기";

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    @DisplayName("올바른 입력값은 모두 통과한다")
    void valid() {
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, PASSWORD, NICKNAME))).isEmpty();
        assertThat(findInvalidFields(new AuthLoginRequest(EMAIL, PASSWORD))).isEmpty();
        assertThat(findInvalidFields(new EmailCodeSendRequest(EMAIL))).isEmpty();
        assertThat(findInvalidFields(new EmailCodeConfirmRequest(EMAIL, "012345"))).isEmpty();
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"", "star", "star@", "@test.com"})
    @DisplayName("이메일 : 비어 있거나 형식이 틀리면 거절한다")
    void invalidEmail(String email) {
        assertThat(findInvalidFields(new AuthRegisterRequest(email, PASSWORD, NICKNAME))).containsOnly("email");
        assertThat(findInvalidFields(new AuthLoginRequest(email, PASSWORD))).containsOnly("email");
        assertThat(findInvalidFields(new EmailCodeSendRequest(email))).containsOnly("email");
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"", "star123", "starstar", "12345678"})
    @DisplayName("가입 비밀번호 : 8자 미만이거나 영문·숫자 중 하나가 없으면 거절한다")
    void invalidPassword(String password) {
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, password, NICKNAME))).containsOnly("password");
    }

    @Test
    @DisplayName("가입 비밀번호 : BCrypt 한도인 72자까지만 허용한다")
    void passwordMaxLength() {
        String password = "a1".repeat(36);

        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, password, NICKNAME))).isEmpty();
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, password + "a", NICKNAME)))
                .containsOnly("password");
    }

    @Test
    @DisplayName("가입 비밀번호 : 72자 이하여도 72바이트를 넘으면 거절한다")
    void passwordMaxByte() {
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, "가".repeat(23) + "ab1", NICKNAME))).isEmpty();
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, "가".repeat(24) + "a1", NICKNAME))).hasSize(1);
    }

    @Test
    @DisplayName("닉네임 : 2~12자만 허용한다")
    void nicknameLength() {
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, PASSWORD, "별"))).containsOnly("nickname");
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, PASSWORD, "별별"))).isEmpty();
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, PASSWORD, "별".repeat(12)))).isEmpty();
        assertThat(findInvalidFields(new AuthRegisterRequest(EMAIL, PASSWORD, "별".repeat(13))))
                .containsOnly("nickname");
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"", "12345", "1234567", "12a456"})
    @DisplayName("인증 코드 : 숫자 6자리가 아니면 거절한다")
    void invalidCode(String code) {
        assertThat(findInvalidFields(new EmailCodeConfirmRequest(EMAIL, code))).containsOnly("code");
    }

    // 규칙을 어긴 필드 이름 목록
    private List<String> findInvalidFields(Object request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .toList();
    }
}
