package starsoverme.domain.notification.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import starsoverme.domain.notification.type.NotificationType;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    private Long receiverId;

    private Long senderId;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private LocalDateTime createdAt;

    @ColumnDefault("false")
    @Column(name = "is_read")
    private boolean read;

    @Builder
    public Notification(Long receiverId, Long senderId, NotificationType type) {
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.type = type;
        this.createdAt = LocalDateTime.now();
        this.read = false;
    }


    public void read() {
        this.read = true;
    }
}
