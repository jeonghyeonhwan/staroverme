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
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.repository.ReportRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final String DEFAULT_ASTRO_LABEL = " 천문";    // 천문현상이 삭제된 경우
    private static final String REPORT_DETAIL_PREFIX = "\n처리 상세내용 : ";    // 신고 처리 알림의 안내 메시지 앞에 붙임

    private final NotificationRepository notificationRepository;
    private final NotificationConverter notificationConverter;
    private final AuthService authService;
    private final AstroEventService astroEventService;
    private final ReportRepository reportRepository;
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
        if (event.getType() == NotificationType.REPORT) {
            messageName = getReportMessageMap(event.getReceiverId(), List.of(notification))
                    .getOrDefault(event.getTargetId(), "");
        }

        NotificationResponse response = notificationConverter
                .toResponse(notification, messageName);

        applicationEventPublisher.publishEvent(response);
    }


    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(Long receiverId) {
        List<Notification> notificationList = notificationRepository
                .findByReceiverIdOrderByNotificationIdDesc(receiverId);

        return toResponses(receiverId, notificationList);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long receiverId) {
        List<Notification> notificationList = notificationRepository
                .findByReceiverIdAndReadFalseOrderByNotificationIdDesc(receiverId);

        return toResponses(receiverId, notificationList);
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
            Long receiverId,
            List<Notification> notificationList
    ) {
        List<Long> senderIdList = notificationList.stream()
                .filter(notification -> notification.getSenderId() != null)
                .map(Notification::getSenderId)
                .distinct()
                .toList();

        Map<Long, String> nicknames = authService.getNicknameMap(senderIdList);
        Map<Long, String> astroLabels = getAstroLabelMap(notificationList);
        Map<Long, String> reportMessages = getReportMessageMap(receiverId, notificationList);

        return notificationList.stream()
                .map(n -> {
                    String messageName = n.getSenderId() == null
                            ? null
                            : nicknames.getOrDefault(n.getSenderId(), "알 수 없음");
                    if (isAstroAlarm(n.getType())) {
                        messageName = astroLabels.getOrDefault(n.getTargetId(), DEFAULT_ASTRO_LABEL);
                    }
                    if (n.getType() == NotificationType.REPORT) {
                        messageName = reportMessages.getOrDefault(n.getTargetId(), "");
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

    // 신고 처리 알림의 문구에 넣을 관리자 안내 메시지 조회 (게시글 번호 → 안내 메시지)
    private Map<Long, String> getReportMessageMap(Long receiverId, List<Notification> notificationList) {
        List<Long> postIdList = notificationList.stream()
                .filter(notification -> notification.getType() == NotificationType.REPORT)
                .map(Notification::getTargetId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 신고 처리 알림이 없으면 조회하지 않음
        return (postIdList.isEmpty()
                ? List.<ReportEntity>of()
                : reportRepository.findByReporter_UserIdAndPost_PostIdIn(receiverId, postIdList))
                .stream()
                .filter(report -> report.getMessage() != null && !report.getMessage().isBlank())
                .collect(Collectors.toMap(
                        report -> report.getPost().getPostId(),
                        report -> REPORT_DETAIL_PREFIX + report.getMessage(),
                        (first, second) -> second));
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