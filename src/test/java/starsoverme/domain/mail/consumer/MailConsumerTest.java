package starsoverme.domain.mail.consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.service.MailService;
import starsoverme.domain.mail.type.MailStatus;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MailConsumerTest {

    @Mock AuthService authService;
    @Mock MailService mailService;
    @Mock JavaMailSender mailSender;
    @InjectMocks MailConsumer mailConsumer;

    private final MailMessage message = MailMessage.builder()
            .mailId(1L).mailAddress("test@test.com").subject("제목").content("내용").build();

    @Test
    @DisplayName("SENT 저장이 실패해도 예외를 던지지 않아 메일이 한 번만 발송된다")
    void sentSaveFailed() {
        given(mailService.getMailById(1L)).willReturn(MailEntity.builder().build());
        doNothing().when(mailService).changeStatus(1L, MailStatus.SENDING);
        doThrow(new RuntimeException("DB 오류")).when(mailService).changeStatus(1L, MailStatus.SENT);

        assertThatCode(() -> mailConsumer.mailReceive(message)).doesNotThrowAnyException();

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("발송이 실패하면 예외를 그대로 던져 재시도하게 한다")
    void sendFailed() {
        given(mailService.getMailById(1L)).willReturn(MailEntity.builder().build());
        doThrow(new MailSendException("발송 실패")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> mailConsumer.mailReceive(message)).isInstanceOf(MailSendException.class);

        verify(mailService, never()).changeStatus(1L, MailStatus.SENT);
    }
}