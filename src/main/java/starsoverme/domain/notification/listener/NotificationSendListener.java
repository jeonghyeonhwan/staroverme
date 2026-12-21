package starsoverme.domain.notification.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.sse.service.SseEmitterService;

@Component
@RequiredArgsConstructor
public class NotificationSendListener {

    private final SseEmitterService sseEmitterService;

    @Async
    @TransactionalEventListener
    public void sendNotification(NotificationResponse payload) {

        sseEmitterService.send(
                payload.getReceiverId(),
                payload.getNotificationId(),
                "notification",
                payload
        );

    }

}
