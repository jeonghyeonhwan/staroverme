package starsoverme.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MailCreateEvent {

    private Long receiverId;

    private String mailAddress;

    private String subject;

    private String content;
}
