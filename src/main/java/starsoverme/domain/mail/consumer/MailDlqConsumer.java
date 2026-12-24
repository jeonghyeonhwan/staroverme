package starsoverme.domain.mail.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import starsoverme.config.rabbitmq.RabbitmqConfig;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.service.MailService;

@Slf4j
@RequiredArgsConstructor
@Component
public class MailDlqConsumer {
    private final MailService mailService;

    @RabbitListener(queues = RabbitmqConfig.DLQ)
    public void mailFailed(MailMessage mailMessage) {
        Long mailId = mailMessage.getMailId();

        mailService.sendFailed(mailId);

        log.error("메일 최종 발송 실패 : {}, to : {}", mailId, mailMessage.getReceiverId());
    }

}
