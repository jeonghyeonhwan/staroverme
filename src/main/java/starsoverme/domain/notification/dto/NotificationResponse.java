package starsoverme.domain.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import starsoverme.domain.notification.type.NotificationType;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class NotificationResponse {

    private Long notificationId;

    private Long receiverId;

    private Long senderId;

    private String message;

    private Long targetId;

    private NotificationType type;

    private LocalDateTime createdAt;

    private boolean read;
}
