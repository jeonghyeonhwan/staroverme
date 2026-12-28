package starsoverme.domain.mail.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.domain.mail.converter.MailConverter;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.repository.MailRepository;
import starsoverme.domain.mail.type.MailStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock
    MailRepository mailRepository;
    @Mock
    ApplicationEventPublisher publisher;
    @Spy
    MailConverter mailConverter;    // 의존성이 없어 진짜 객체로 변환 결과까지 확인
    @InjectMocks
    MailService mailService;

    @Test
    @DisplayName("생성 : 메일을 발송 대기로 저장하고 발행 이벤트를 보낸다")
    void create() {
        // given
        MailEntity mail = MailEntity.builder()
                .receiverId(1L)
                .subject("제목")
                .content("본문")
                .build();

        // when
        mailService.create(mail);

        // then
        verify(mailRepository).save(mail);
        assertThat(mail.getStatus()).isEqualTo(MailStatus.PENDING);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        MailMessage message = (MailMessage) captor.getValue();
        assertThat(message.getReceiverId()).isEqualTo(1L);
        assertThat(message.getSubject()).isEqualTo("제목");
        assertThat(message.getContent()).isEqualTo("본문");
    }
}
