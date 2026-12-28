package starsoverme.domain.mail.consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.domain.mail.converter.MailConverter;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.repository.MailRepository;
import starsoverme.domain.mail.service.MailService;
import starsoverme.domain.mail.type.MailStatus;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MailDlqConsumerTest {

    private static final Long MAIL_ID = 1L;

    @Mock
    MailRepository mailRepository;
    @Mock
    ApplicationEventPublisher publisher;

    @Test
    @DisplayName("최종 실패 : 발송 중이던 메일을 발송 실패로 바꾼다")
    void mailFailed() {
        // given
        MailService mailService = new MailService(mailRepository, new MailConverter(), publisher);
        MailDlqConsumer consumer = new MailDlqConsumer(mailService);

        // when
        consumer.mailFailed(MailMessage.builder().mailId(MAIL_ID).build());

        // then
        verify(mailRepository).updateStatusWhen(MAIL_ID, MailStatus.SENDING, MailStatus.FAILED);
    }
}
