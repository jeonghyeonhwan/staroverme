package starsoverme.domain.mail.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import starsoverme.config.rabbitmq.RabbitmqConfig;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.service.MailService;
import starsoverme.domain.mail.type.MailStatus;

@Slf4j
@RequiredArgsConstructor
@Component
public class MailConsumer {

    private final AuthService authService;
    private final MailService mailService;
    private final JavaMailSender mailSender;

    @RabbitListener(queues = RabbitmqConfig.MAIL_QUEUE)
    public void mailReceive(MailMessage mailMessage) {
        Long mailId = mailMessage.getMailId();

        if(mailService.getMailById(mailId).getStatus().equals(MailStatus.SENT)) {
            log.info("이미 발송된 메일입니다");
            return;
        }

        mailService.changeStatus(mailId, MailStatus.SENDING);

        String to = mailMessage.getMailAddress();
        if (to == null) {
            to = authService.getEmail(mailMessage.getReceiverId());
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject(mailMessage.getSubject());
        mail.setText(mailMessage.getContent());

        mailSender.send(mail);

        try {
            mailService.changeStatus(mailId, MailStatus.SENT);
            log.info("메일 발송 완료 : {}, to : {}", mailId, mailMessage.getReceiverId());
        } catch (Exception e) {
            log.error("메일은 발송됐으나 SENT 저장 실패 : {}", mailId, e);
        }
    }

}
