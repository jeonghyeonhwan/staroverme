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
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import starsoverme.domain.auth.entity.EmailVerificationEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.auth.repository.EmailVerificationRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    private static final String EMAIL = "star@test.com";
    private static final String CODE = "012345";

    @Mock
    EmailVerificationRepository emailVerificationRepository;

    @Mock
    AuthRepository authRepository;

    @Mock
    JavaMailSender mailSender;

    @InjectMocks
    EmailVerificationService emailVerificationService;

    @Test
    @DisplayName("발송 : 6자리 코드를 저장하고 같은 코드를 메일로 보낸다")
    void sendCode() {
        given(emailVerificationRepository.findByEmail(EMAIL)).willReturn(Optional.empty());
        given(emailVerificationRepository.save(any())).willAnswer(call -> call.getArgument(0));

        emailVerificationService.sendCode(EMAIL);

        ArgumentCaptor<EmailVerificationEntity> entity = ArgumentCaptor.forClass(EmailVerificationEntity.class);
        ArgumentCaptor<SimpleMailMessage> mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailVerificationRepository).save(entity.capture());
        verify(mailSender).send(mail.capture());
        assertThat(entity.getValue().getCode()).matches("\\d{6}");
        assertThat(mail.getValue().getTo()).containsExactly(EMAIL);
        assertThat(mail.getValue().getText()).contains(entity.getValue().getCode());
    }

    @Test
    @DisplayName("발송 : 이미 가입된 이메일이면 보내지 않는다")
    void sendCodeDuplicateEmail() {
        given(authRepository.existsByEmail(EMAIL)).willReturn(true);

        assertError(() -> emailVerificationService.sendCode(EMAIL), ErrorCode.DUPLICATE_EMAIL);
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("발송 : 1분 안에 다시 요청하면 거절한다")
    void sendCodeTooSoon() {
        givenVerification(LocalDateTime.now().plusMinutes(5));

        assertError(() -> emailVerificationService.sendCode(EMAIL), ErrorCode.VERIFICATION_RESEND_LIMIT);
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("발송 : 메일 발송에 실패하면 저장한 코드를 지운다")
    void sendCodeMailFailed() {
        given(emailVerificationRepository.findByEmail(EMAIL)).willReturn(Optional.empty());
        given(emailVerificationRepository.save(any())).willAnswer(call -> call.getArgument(0));
        willThrow(new MailSendException("실패")).given(mailSender).send(any(SimpleMailMessage.class));

        assertError(() -> emailVerificationService.sendCode(EMAIL), ErrorCode.VERIFICATION_MAIL_FAILED);
        verify(emailVerificationRepository).delete(any());
    }

    @Test
    @DisplayName("확인 : 코드가 맞으면 인증되고, 가입에 한 번 쓰면 삭제된다")
    void confirmAndUse() {
        EmailVerificationEntity verification = givenVerification(LocalDateTime.now().plusMinutes(5));

        emailVerificationService.confirmCode(EMAIL, CODE);
        assertThat(verification.isVerified()).isTrue();

        emailVerificationService.useVerification(EMAIL);
        verify(emailVerificationRepository).delete(verification);
    }

    @Test
    @DisplayName("확인 : 5번 틀리면 맞는 코드도 거절한다")
    void confirmFailLimit() {
        givenVerification(LocalDateTime.now().plusMinutes(5));

        for (int i = 0; i < 5; i++) {
            assertError(() -> emailVerificationService.confirmCode(EMAIL, "999999"),
                    ErrorCode.INVALID_VERIFICATION_CODE);
        }
        assertError(() -> emailVerificationService.confirmCode(EMAIL, CODE), ErrorCode.VERIFICATION_FAIL_LIMIT);
    }

    @Test
    @DisplayName("확인 : 만료된 코드는 거절한다")
    void confirmExpired() {
        givenVerification(LocalDateTime.now().minusSeconds(1));

        assertError(() -> emailVerificationService.confirmCode(EMAIL, CODE), ErrorCode.EXPIRED_VERIFICATION_CODE);
    }

    @Test
    @DisplayName("가입 : 인증하지 않은 이메일은 거절한다")
    void useNotVerified() {
        givenVerification(LocalDateTime.now().plusMinutes(5));

        assertError(() -> emailVerificationService.useVerification(EMAIL), ErrorCode.EMAIL_NOT_VERIFIED);
    }

    private EmailVerificationEntity givenVerification(LocalDateTime expiresAt) {
        EmailVerificationEntity verification = EmailVerificationEntity.builder().email(EMAIL).build();
        verification.issueCode(CODE, LocalDateTime.now(), expiresAt);
        given(emailVerificationRepository.findByEmail(EMAIL)).willReturn(Optional.of(verification));
        return verification;
    }

    private void assertError(ThrowingCallable call, ErrorCode errorCode) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(errorCode));
    }
}
