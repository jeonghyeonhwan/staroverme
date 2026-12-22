package starsoverme.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import starsoverme.domain.notification.type.NotificationType;

@Getter
@Builder
@AllArgsConstructor
public class NotificationCreatedEvent {
    private Long receiverId;

    private Long senderId;

    // postId
    private Long targetId;

    private NotificationType type;
}
