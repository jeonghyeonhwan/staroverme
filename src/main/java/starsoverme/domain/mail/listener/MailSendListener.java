package starsoverme.domain.mail.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.producer.MailProducer;

@RequiredArgsConstructor
@Component
public class MailSendListener {

    private final MailProducer mailProducer;

    @TransactionalEventListener
    public void sendMail(MailMessage mailMessage) {
        mailProducer.sendMail(mailMessage);
    }
}
