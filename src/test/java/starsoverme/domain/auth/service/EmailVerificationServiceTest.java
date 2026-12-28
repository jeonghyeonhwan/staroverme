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
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.domain.auth.entity.EmailVerificationEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.auth.repository.EmailVerificationRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    private static final String EMAIL = "star@test.com";
    private static final String CODE = "012345";

    @Mock
    EmailVerificationRepository emailVerificationRepository;

    @Mock
    AuthRepository authRepository;

    @Mock
    ApplicationEventPublisher publisher;

    @InjectMocks
    EmailVerificationService emailVerificationService;

    @Test
    @DisplayName("발송 : 6자리 코드를 저장하고 같은 코드가 담긴 메일을 요청한다")
    void sendCode() {
        given(emailVerificationRepository.findByEmail(EMAIL)).willReturn(Optional.empty());

        emailVerificationService.sendCode(EMAIL);

        ArgumentCaptor<EmailVerificationEntity> entity = ArgumentCaptor.forClass(EmailVerificationEntity.class);
        verify(emailVerificationRepository).save(entity.capture());
        assertThat(entity.getValue().getCode()).matches("\\d{6}");

        MailCreateEvent mail = publishedMail();
        assertThat(mail.getMailAddress()).isEqualTo(EMAIL);
        assertThat(mail.getReceiverId()).isNull();    // 가입 전이라 회원 ID 가 없음
        assertThat(mail.getContent()).contains(entity.getValue().getCode());
    }

    @Test
    @DisplayName("발송 : 이미 가입된 이메일이면 보내지 않는다")
    void sendCodeDuplicateEmail() {
        given(authRepository.existsByEmail(EMAIL)).willReturn(true);

        assertError(() -> emailVerificationService.sendCode(EMAIL), ErrorCode.DUPLICATE_EMAIL);
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("발송 : 1분 안에 다시 요청하면 거절한다")
    void sendCodeTooSoon() {
        givenVerification(LocalDateTime.now().plusMinutes(5));

        assertError(() -> emailVerificationService.sendCode(EMAIL), ErrorCode.VERIFICATION_RESEND_LIMIT);
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("발송 : 1분이 지나면 새 코드로 바꿔 다시 보낸다")
    void sendCodeAgain() {
        LocalDateTime sentAt = LocalDateTime.now().minusSeconds(61);
        EmailVerificationEntity verification = EmailVerificationEntity.builder().email(EMAIL).build();
        verification.issueCode("이전 코드", sentAt, sentAt.plusMinutes(5));
        given(emailVerificationRepository.findByEmail(EMAIL)).willReturn(Optional.of(verification));

        emailVerificationService.sendCode(EMAIL);

        verify(emailVerificationRepository).save(verification);
        assertThat(verification.getCode()).matches("\\d{6}");
        assertThat(publishedMail().getContent()).contains(verification.getCode());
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

    private MailCreateEvent publishedMail() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        return (MailCreateEvent) captor.getValue();
    }

    private void assertError(ThrowingCallable call, ErrorCode errorCode) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(errorCode));
    }
}
