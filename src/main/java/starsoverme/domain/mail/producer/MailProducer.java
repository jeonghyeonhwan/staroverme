package starsoverme.domain.mail.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import starsoverme.config.rabbitmq.RabbitmqConfig;
import starsoverme.domain.mail.dto.MailMessage;

@Slf4j
@RequiredArgsConstructor
@Component
public class MailProducer {
    private final RabbitTemplate rabbitTemplate;


    public void sendMail(MailMessage mailMessage){
        rabbitTemplate.convertAndSend(
                RabbitmqConfig.MAIL_EXCHANGE,
                RabbitmqConfig.MAIL_ROUTING_KEY,
                mailMessage
        );
        log.info("메일 요청 등록 : {}, to : {}", mailMessage.getMessageId(), mailMessage.getReceiver());
    }

}
