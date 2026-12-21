package starsoverme.domain.notification.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationConverter notificationConverter;
    private final AuthRepository authRepository;
    private final ApplicationEventPublisher applicationEventPublisher;


    public void create(NotificationCreatedEvent event) {
        Notification notification = Notification.builder()
                        .receiverId(event.getReceiverId())
                        .senderId(event.getSenderId())
                        .targetId(event.getTargetId())
                        .type(event.getType())
                        .build();

        notificationRepository.save(notification);

        // TODO : authService에 닉네임 가져오는 메서드 만들기
        String senderNickname = null;
        if (event.getSenderId() != null) {
            senderNickname = authRepository.findById(event.getSenderId())
                    // TODO : authService에 getNickname
                    .map(AuthEntity::getNickname)
                    .orElse("알 수 없음");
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
                // TODO : 공통 응답 규격으로 맞추기(에러)
                .orElseThrow(() -> new IllegalArgumentException("알림이 존재하지 않습니다."));

        notification.read();
    }

    @Transactional
    public void readAll(Long receiverId) {
        notificationRepository.readAll(receiverId);
    }

    // TODO : AuthService에 Map<Long, String> getNicknameMap(List<Long> userIdList) 만들기
    private List<NotificationResponse> toResponses(
            List<Notification> notificationList
    ) {
        List<Long> senderIdList = notificationList.stream()
                .filter(notification -> notification.getSenderId() != null)
                .map(Notification::getSenderId)
                .distinct()
                .toList();

        Map<Long, String> nicknames = authRepository.findAllById(senderIdList).stream()
                .collect(Collectors.toMap(AuthEntity::getUserId, AuthEntity::getNickname));

        return notificationList.stream()
                .map(n -> notificationConverter.toResponse(n,
                        nicknames.getOrDefault(n.getSenderId(), "알 수 없음")))
                .toList();
    }
}