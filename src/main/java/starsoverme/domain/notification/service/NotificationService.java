package starsoverme.domain.notification.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.astro.service.AstroEventService;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final String DEFAULT_ASTRO_LABEL = " 천문";    // 천문현상이 삭제된 경우

    private final NotificationRepository notificationRepository;
    private final NotificationConverter notificationConverter;
    private final AuthService authService;
    private final AstroEventService astroEventService;
    private final ApplicationEventPublisher applicationEventPublisher;


    @Transactional
    public void create(NotificationCreatedEvent event) {
        AuthEntity authEntity = authService.findById(event.getReceiverId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));

        if(!isAlarm(authEntity, event.getType())) {
            return;
        }

        Notification notification = Notification.builder()
                        .receiverId(event.getReceiverId())
                        .senderId(event.getSenderId())
                        .targetId(event.getTargetId())
                        .type(event.getType())
                        .build();

        notificationRepository.save(notification);

        String messageName = null;
        if (event.getSenderId() != null) {
            messageName = authService.getNickname(event.getSenderId());
        }
        if (isAstroAlarm(event.getType())) {
            messageName = getAstroLabelMap(List.of(notification))
                    .getOrDefault(event.getTargetId(), DEFAULT_ASTRO_LABEL);
        }

        NotificationResponse response = notificationConverter
                .toResponse(notification, messageName);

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
    public void read(Long receiverId, Long notificationId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .filter(n -> n.getReceiverId().equals(receiverId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_NOTIFICATION));

        notification.read();
    }

    @Transactional
    public void readAll(Long receiverId) {
        notificationRepository.readAll(receiverId);
    }

    @Transactional
    public void delete(Long receiverId, Long notificationId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .filter(n -> n.getReceiverId().equals(receiverId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_NOTIFICATION));

        notificationRepository.delete(notification);
    }

    @Transactional
    public void deleteAll(Long receiverId) {
        notificationRepository.deleteAllByReceiverId(receiverId);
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
        Map<Long, String> astroLabels = getAstroLabelMap(notificationList);

        return notificationList.stream()
                .map(n -> {
                    String messageName = n.getSenderId() == null
                            ? null
                            : nicknames.getOrDefault(n.getSenderId(), "알 수 없음");
                    if (isAstroAlarm(n.getType())) {
                        messageName = astroLabels.getOrDefault(n.getTargetId(), DEFAULT_ASTRO_LABEL);
                    }

                    return notificationConverter.toResponse(n, messageName);
                })
                .toList();
    }


    // 천문현상 알림의 문구에 넣을 날짜와 현상명 조회
    private Map<Long, String> getAstroLabelMap(List<Notification> notificationList) {
        List<Long> eventIdList = notificationList.stream()
                .filter(notification -> isAstroAlarm(notification.getType()))
                .map(Notification::getTargetId)
                .distinct()
                .toList();

        return astroEventService.getAlarmLabelMap(eventIdList);
    }

    private boolean isAstroAlarm(NotificationType type) {
        return type == NotificationType.ASTRO_WEEK_BEFORE || type == NotificationType.ASTRO_DAY_BEFORE;
    }

    private boolean isAlarm(AuthEntity authEntity, NotificationType type) {
        return switch(type) {
            case LIKE, COMMENT,  FOLLOW -> authEntity.isActivityAlarm();
            case SUBSCRIPTION, SUBSCRIPTION_START, SUBSCRIPTION_CANCELED, SUBSCRIPTION_RENEW_SOON,
                 SUBSCRIPTION_EXPIRE_SOON, SUBSCRIPTION_EXPIRED -> authEntity.isSubscriptionAlarm();
            case SPOT, ASTRO, ASTRO_WEEK_BEFORE, ASTRO_DAY_BEFORE -> authEntity.isSpotAlarm();
            case REPORT -> true;
        };
    }
}