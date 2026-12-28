package starsoverme.domain.notification.listener;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.notification.service.NotificationService;
import starsoverme.domain.notification.type.NotificationType;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    NotificationService notificationService;
    @InjectMocks
    NotificationEventListener listener;

    @Test
    @DisplayName("본인 글에 직접 누른 좋아요는 알림을 만들지 않는다")
    void onNotification_self() {
        listener.onNotification(eventOf(1L, 1L, NotificationType.LIKE));

        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("보낸 사람이 없는 시스템 알림도 만든다")
    void onNotification_system() {
        NotificationCreatedEvent event = eventOf(1L, null, NotificationType.REPORT);

        listener.onNotification(event);

        verify(notificationService).create(event);
    }

    private NotificationCreatedEvent eventOf(Long receiverId, Long senderId, NotificationType type) {
        return NotificationCreatedEvent.builder()
                .receiverId(receiverId)
                .senderId(senderId)
                .type(type)
                .build();
    }
}
