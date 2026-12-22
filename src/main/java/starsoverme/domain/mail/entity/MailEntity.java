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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mailId;

    private Long receiverId;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private MailStatus status;

    private LocalDateTime createdAt;


    @Builder
    public MailEntity(Long receiverId,
                      String subject,
                      String content
    ) {
        this.receiverId = receiverId;
        this.subject = subject;
        this.content = content;
        this.status = MailStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void changeMailStatus(MailStatus status) {
        this.status = status;
    }

}
