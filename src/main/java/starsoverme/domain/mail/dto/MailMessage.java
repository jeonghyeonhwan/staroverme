package starsoverme.domain.mail.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class MailMessage {
    private Long mailId;

    private Long receiverId;

    private String mailAddress;

    private String subject;

    private String content;

}
