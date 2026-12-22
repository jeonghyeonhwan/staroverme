package starsoverme.domain.mail.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import starsoverme.config.rabbitmq.RabbitmqConfig;
import starsoverme.domain.mail.dto.MailMessage;

@RequiredArgsConstructor
@Component
public class MailConsumer {

    @RabbitListener(queues = RabbitmqConfig.MAIL_QUEUE)
    public void mailReceive(MailMessage mailMessage){
        // TODO : 실제로 메일 전송 로직 작성
    }

}
