package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import starsoverme.domain.auth.dto.AuthRegisterRequest;
import starsoverme.domain.auth.dto.AuthRegisterResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

// 회원가입과 이메일 조회 검증
@ExtendWith(MockitoExtension.class)
class AuthServiceSignupTest {

    private static final String EMAIL = "star@test.com";
    private static final String RAW_PASSWORD = "star1234";
    private static final String ENCODED_PASSWORD = "encoded-star1234";
    private static final String NICKNAME = "별지기";

    @Mock
    AuthRepository authRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    EmailVerificationService emailVerificationService;

    @InjectMocks
    AuthServiceImpl authService;

    @Test
    @DisplayName("회원가입 : 비밀번호를 암호화해 저장하고 가입한 회원 정보를 반환한다")
    void createUser() {
        given(passwordEncoder.encode(RAW_PASSWORD)).willReturn(ENCODED_PASSWORD);

        AuthRegisterResponse response = authService.createUser(createRequest());

        ArgumentCaptor<AuthEntity> saved = ArgumentCaptor.forClass(AuthEntity.class);
        verify(authRepository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo(ENCODED_PASSWORD);
        assertThat(saved.getValue().getRole()).isEqualTo("FREE");
        assertThat(saved.getValue().getStatus()).isEqualTo("ACTIVE");
        assertThat(response.getEmail()).isEqualTo(EMAIL);
        assertThat(response.getNickname()).isEqualTo(NICKNAME);
        verify(emailVerificationService).useVerification(EMAIL);
    }

    @Test
    @DisplayName("회원가입 : 이메일이 중복이면 저장하지 않고 인증 기록도 쓰지 않는다")
    void createUserDuplicateEmail() {
        given(authRepository.existsByEmail(EMAIL)).willReturn(true);

        assertError(() -> authService.createUser(createRequest()), ErrorCode.DUPLICATE_EMAIL);
        verify(authRepository, never()).save(any());
        verifyNoInteractions(emailVerificationService);
    }

    @Test
    @DisplayName("회원가입 : 닉네임이 중복이면 저장하지 않고 인증 기록도 쓰지 않는다")
    void createUserDuplicateNickname() {
        given(authRepository.existsByNickname(NICKNAME)).willReturn(true);

        assertError(() -> authService.createUser(createRequest()), ErrorCode.DUPLICATE_NICKNAME);
        verify(authRepository, never()).save(any());
        verifyNoInteractions(emailVerificationService);
    }

    @Test
    @DisplayName("회원가입 : 이메일 인증을 하지 않았으면 저장하지 않는다")
    void createUserNotVerified() {
        willThrow(new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED))
                .given(emailVerificationService).useVerification(EMAIL);

        assertError(() -> authService.createUser(createRequest()), ErrorCode.EMAIL_NOT_VERIFIED);
        verify(authRepository, never()).save(any());
    }

    @Test
    @DisplayName("이메일 조회 : 존재하는 회원이면 이메일을 반환한다")
    void getEmail() {
        AuthEntity user = AuthEntity.builder().email(EMAIL).build();
        given(authRepository.findById(5L)).willReturn(Optional.of(user));

        assertThat(authService.getEmail(5L)).isEqualTo(EMAIL);
    }

    @Test
    @DisplayName("이메일 조회 : 없는 회원이면 NOT_FOUND_USER 예외")
    void getEmailNotFound() {
        given(authRepository.findById(999L)).willReturn(Optional.empty());

        assertError(() -> authService.getEmail(999L), ErrorCode.NOT_FOUND_USER);
    }

    private AuthRegisterRequest createRequest() {
        return new AuthRegisterRequest(EMAIL, RAW_PASSWORD, NICKNAME);
    }

    private void assertError(ThrowingCallable call, ErrorCode errorCode) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(errorCode));
    }
}
