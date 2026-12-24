package starsoverme.domain.mail.producer;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import starsoverme.config.rabbitmq.RabbitmqConfig;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.service.MailService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;


@Slf4j
@RequiredArgsConstructor
@Component
public class MailProducer {
    private final RabbitTemplate rabbitTemplate;
    private final MailService mailService;

    @PostConstruct
    public void callback() {
        // EXCHANGE로 넘어가면 ack = true 반환
        rabbitTemplate.setConfirmCallback((correlation,
                                           ack,
                                           cause) -> {
            String id = correlation != null ? correlation.getId() : null;
            if(ack) {
                if (correlation != null && correlation.getReturned() != null) {
                    // EXCHANGE까지는 갔지만 QUEUE를 못 찾아 반환된 경우
                    mailService.publishFailed(Long.parseLong(id));
                    log.warn("메일 라우팅 실패 : {}", id);
                } else {
                    log.info("메일 발행 완료 : {}", id);
                }
            } else {
                // ack = false : exchange에 넘기지 못 했을 때(exchange 없거나 보내는 도중 서버 종료) 메일 상태 변경.
                if(id != null) {
                    mailService.publishFailed(Long.parseLong(id));
                    log.warn("메일 발행 실패 - {}", cause);
                } else {
                    log.error("메일 발행 에러");
                    throw new BusinessException(ErrorCode.NOT_FOUND_MAIL);
                }

            }
                });

        // Exchange -> QUEUE를 못 찾을 때 (이 때 ack = true)
        rabbitTemplate.setReturnsCallback(returnedMessage ->
                log.warn("큐를 찾지 못함 - routing_key : {}, 원인 : {}",
                        returnedMessage.getRoutingKey(), returnedMessage.getReplyText())
        );

    }


    public void sendMail(MailMessage mailMessage) {
        Long mailId = mailMessage.getMailId();

        try {
            rabbitTemplate.convertAndSend(
                    RabbitmqConfig.MAIL_EXCHANGE,
                    RabbitmqConfig.MAIL_ROUTING_KEY,
                    mailMessage,
                    new CorrelationData(String.valueOf(mailId))
            );
            log.info("메일 요청 등록 : {}, to : {}", mailId, mailMessage.getReceiverId());
        } catch (AmqpException e) {
            log.error("메일 발행 실패 : {}", mailId, e);
            mailService.publishFailed(mailId);
        }
    }

}
