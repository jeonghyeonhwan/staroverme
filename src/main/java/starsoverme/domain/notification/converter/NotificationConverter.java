package starsoverme.domain.notification.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;

import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.spot.entity.ObservationSpotEntity;
import starsoverme.domain.spot.repository.ObservationSpotRepository;

@Component
@RequiredArgsConstructor
public class NotificationConverter {

    private final ObservationSpotRepository spotRepository;

    public NotificationResponse toResponse(Notification notification, String senderName) {
        if (notification.getType() == NotificationType.SPOT) {
            senderName = spotRepository.findById(notification.getTargetId())
                    .map(ObservationSpotEntity::getSpotName).orElse("관심 관측지");
        }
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
