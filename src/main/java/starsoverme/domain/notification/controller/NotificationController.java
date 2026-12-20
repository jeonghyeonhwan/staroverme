package starsoverme.domain.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import starsoverme.domain.notification.dto.NotificationPayload;
import starsoverme.domain.notification.service.NotificationService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationPayload> getNotifications(
            @RequestParam Long receiverId
    ) {
        return notificationService.getNotifications(receiverId);
    }

    @PatchMapping("/{notificationId}/read")
    public void read(
            @PathVariable Long notificationId
    ) {
        notificationService.read(notificationId);
    }

    @GetMapping("/unread")
    public List<NotificationPayload> getUnreadNotifications(
            @RequestParam Long receiverId
    ) {
        return notificationService.getUnreadNotifications(receiverId);
    }

    @PatchMapping("/{receiverId}/read-all")
    public void readAll(
            @PathVariable Long receiverId
    ) {
        notificationService.readAll(receiverId);
    }
}
