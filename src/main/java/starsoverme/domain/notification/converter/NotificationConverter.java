package starsoverme.domain.notification.converter;

import org.springframework.stereotype.Component;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;

@Component
public class NotificationConverter {

    public NotificationResponse toResponse(Notification notification, String senderName) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .receiverId(notification.getReceiverId())
                .senderId(notification.getSenderId())
                .message(notification.getType().toMessage(senderName))
                .targetId(notification.getTargetId())
                .createdAt(notification.getCreatedAt())
                .type(notification.getType())
                .read(notification.isRead())
                .build();
    }
}
