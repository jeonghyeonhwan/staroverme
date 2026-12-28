package starsoverme.domain.mail.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.service.MailService;

@RequiredArgsConstructor
@Component
public class MailListener {

    private final MailService mailService;

    @EventListener
    public void receiveMail(MailCreateEvent event) {
        MailEntity mailEntity = MailEntity.builder()
                .receiverId(event.getReceiverId())
                .mailAddress(event.getMailAddress())
                .subject(event.getSubject())
                .content(event.getContent())
                .build();

        mailService.create(mailEntity);

    }
}
