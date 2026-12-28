package starsoverme.domain.mail.converter;

import org.springframework.stereotype.Component;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.entity.MailEntity;

@Component
public class MailConverter {

    public MailMessage toMailMessage(MailEntity mailEntity) {
        return MailMessage.builder()
                .mailId(mailEntity.getMailId())
                .receiverId(mailEntity.getReceiverId())
                .mailAddress(mailEntity.getMailAddress())
                .subject(mailEntity.getSubject())
                .content(mailEntity.getContent())
                .build();
    }

}
