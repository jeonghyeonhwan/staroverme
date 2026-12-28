package starsoverme.domain.notification.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationConverter notificationConverter;
    private final AuthService authService;
    private final ApplicationEventPublisher applicationEventPublisher;


    @Transactional
    public void create(NotificationCreatedEvent event) {
        Notification notification = Notification.builder()
                        .receiverId(event.getReceiverId())
                        .senderId(event.getSenderId())
                        .targetId(event.getTargetId())
                        .type(event.getType())
                        .build();

        notificationRepository.save(notification);

        String senderNickname = null;
        if (event.getSenderId() != null) {
            senderNickname = authService.getNickname(event.getSenderId());
        }

        NotificationResponse response = notificationConverter
                .toResponse(notification, senderNickname);

        applicationEventPublisher.publishEvent(response);
    }


    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(Long receiverId) {
        List<Notification> notificationList = notificationRepository
                .findByReceiverIdOrderByNotificationIdDesc(receiverId);

        return toResponses(notificationList);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long receiverId) {
        List<Notification> notificationList = notificationRepository
                .findByReceiverIdAndReadFalseOrderByNotificationIdDesc(receiverId);

        return toResponses(notificationList);
    }

    @Transactional
    public void read(Long notificationId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("알림이 존재하지 않습니다."));

        notification.read();
    }

    @Transactional
    public void readAll(Long receiverId) {
        notificationRepository.readAll(receiverId);
    }

    private List<NotificationResponse> toResponses(
            List<Notification> notificationList
    ) {
        List<Long> senderIdList = notificationList.stream()
                .filter(notification -> notification.getSenderId() != null)
                .map(Notification::getSenderId)
                .distinct()
                .toList();

        Map<Long, String> nicknames = authService.getNicknameMap(senderIdList);

        return notificationList.stream()
                .map(n -> notificationConverter.toResponse(n,
                        n.getSenderId() == null ? null : nicknames.getOrDefault(n.getSenderId(), "알 수 없음")))
                .toList();
    }
}