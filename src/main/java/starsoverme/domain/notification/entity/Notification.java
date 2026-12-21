package starsoverme.domain.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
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

    private Long senderId;      // 시스템 알림이면 null

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private Long targetId;      // type에 따라 게시물/결제/관측지 id, 없으면 null

    private LocalDateTime createdAt;

    @ColumnDefault("false")
    @Column(name = "is_read")
    private boolean read;

    @Builder
    public Notification(Long receiverId, Long senderId, NotificationType type, Long targetId) {
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.type = type;
        this.targetId = targetId;
        this.createdAt = LocalDateTime.now();
        this.read = false;
    }

    public void read() {
        this.read = true;
    }
}