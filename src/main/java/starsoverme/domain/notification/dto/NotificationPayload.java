package starsoverme.domain.notification.dto;

import lombok.*;
import starsoverme.domain.notification.type.NotificationType;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class NotificationPayload {

    private Long notificationId;

    private Long receiverId;

    private Long senderId;

    private String message;

    private Long targetId;

    private NotificationType type;

    private LocalDateTime createdAt;

    private boolean read;
}
