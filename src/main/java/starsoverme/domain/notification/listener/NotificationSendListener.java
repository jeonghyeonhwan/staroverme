package starsoverme.domain.notification.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import starsoverme.domain.notification.dto.NotificationPayload;

@Component
@RequiredArgsConstructor
public class NotificationSendListener {

    @Async
    @TransactionalEventListener
    public void sendNotification(NotificationPayload payload) {
        // TODO : sseEmitter.send

    }

}
