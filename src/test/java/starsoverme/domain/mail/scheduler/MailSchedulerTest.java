package starsoverme.domain.mail.scheduler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.domain.mail.converter.MailConverter;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.repository.MailRepository;
import starsoverme.domain.mail.service.MailService;
import starsoverme.domain.mail.type.MailStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MailSchedulerTest {

    private static final Long MAIL_ID = 1L;

    @Mock
    MailRepository mailRepository;
    @Mock
    ApplicationEventPublisher publisher;

    @Test
    @DisplayName("재전송 : 10분 넘게 발송되지 않은 메일을 대기로 바꾸고 다시 발행한다")
    void resendUnsentMails() {
        // given
        MailScheduler scheduler = new MailScheduler(
                new MailService(mailRepository, new MailConverter(), publisher));
        MailEntity mail = MailEntity.builder().receiverId(1L).subject("제목").content("본문").build();
        mail.changeMailStatus(MailStatus.FAILED);
        given(mailRepository.findUnsentMailId(
                eq(List.of(MailStatus.PENDING, MailStatus.FAILED)), any())).willReturn(List.of(MAIL_ID));
        given(mailRepository.findById(MAIL_ID)).willReturn(Optional.of(mail));

        // when
        scheduler.resendUnsentMails();

        // then
        ArgumentCaptor<LocalDateTime> before = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(mailRepository).findUnsentMailId(any(), before.capture());
        assertThat(before.getValue())
                .isCloseTo(LocalDateTime.now().minusMinutes(10), within(10, ChronoUnit.SECONDS));
        assertThat(mail.getStatus()).isEqualTo(MailStatus.PENDING);
        assertThat(mail.getTryCount()).isEqualTo(1);
        verify(publisher).publishEvent(any(MailMessage.class));
    }
}
