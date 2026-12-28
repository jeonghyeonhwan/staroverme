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

    private String mailAddress;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private MailStatus status;

    private LocalDateTime createdAt;

    private int tryCount;

    private LocalDateTime lastTryAt;

    @Builder
    public MailEntity(Long receiverId,
                      String subject,
                      String content,
                      String mailAddress
    ) {
        this.receiverId = receiverId;
        this.subject = subject;
        this.content = content;
        this.mailAddress = mailAddress;
        this.status = MailStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.tryCount = 0;
        this.lastTryAt = LocalDateTime.now();
    }

    public void changeMailStatus(MailStatus status) {
        this.status = status;
    }

    public void prepareResend() {
        this.status = MailStatus.PENDING;
        this.tryCount++;
        this.lastTryAt = mailAddress == null ? LocalDateTime.now() : null;
    }

}
