package starsoverme.domain.mail.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
public class MailMessage {
    private String messageId;

    private String receiver;

    private String subject;

    private String content;

}
