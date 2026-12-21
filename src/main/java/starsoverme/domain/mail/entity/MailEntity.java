package starsoverme.domain.mail.entity;

import jakarta.persistence.*;
import lombok.*;
import starsoverme.domain.mail.type.MailStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "mail_message")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MailEntity {

    @Id
    @Column(name = "message_id", length = 100)
    private String messageId;

    private String receiver;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private MailStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


    @Builder
    public MailEntity(String messageId,
                      String receiver,
                      String subject,
                      String content
    ) {
        this.messageId = messageId;
        this.receiver = receiver;
        this.subject = subject;
        this.content = content;
        this.status = MailStatus.SENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void changeMailStatus(MailStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

}
