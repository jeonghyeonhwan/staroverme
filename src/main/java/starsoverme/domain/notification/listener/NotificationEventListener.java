package starsoverme.domain.notification.listener;


import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.notification.service.NotificationService;

import java.util.Objects;

@RequiredArgsConstructor
@Component
public class NotificationEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void onNotification(NotificationCreatedEvent event) {
        if (Objects.equals(event.getSenderId(), event.getReceiverId())) {
            return;
        }

        notificationService.create(event);

    }

}
