package starsoverme.domain.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.service.NotificationService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/all")
    public List<NotificationResponse> getNotifications(
            @AuthenticationPrincipal Long receiverId
    ) {
        return notificationService.getNotifications(receiverId);
    }

    @PatchMapping("/{notificationId}/read")
    public void read(
            @AuthenticationPrincipal Long receiverId,
            @PathVariable Long notificationId
    ) {
        notificationService.read(receiverId, notificationId);
    }

    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            @AuthenticationPrincipal Long receiverId
    ) {
        return notificationService.getUnreadNotifications(receiverId);
    }

    @PatchMapping("/read-all")
    public void readAll(
            @AuthenticationPrincipal Long receiverId
    ) {
        notificationService.readAll(receiverId);
    }

    @DeleteMapping("/{notificationId}")
    public void delete(
            @AuthenticationPrincipal Long receiverId,
            @PathVariable Long notificationId
    ) {
        notificationService.delete(receiverId, notificationId);
    }

    @DeleteMapping("/all")
    public void deleteAll(
            @AuthenticationPrincipal Long receiverId
    ) {
        notificationService.deleteAll(receiverId);
    }
}
