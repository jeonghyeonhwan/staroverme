package starsoverme.domain.sse.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import starsoverme.config.sse.SseConfig;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;
import starsoverme.domain.sse.repository.SseEmitterRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseEmitterService {

    private final SseEmitterRepository sseEmitterRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationConverter notificationConverter;
    private final AuthRepository authRepository;

    public SseEmitter subscribe(Long receiverId, Long lastEventId) {

        SseEmitter emitter = new SseEmitter(SseConfig.DEFAULT_TIME);

        emitter.onCompletion(() -> {
            log.info("SSE 연결 종료 : {}", receiverId);

            sseEmitterRepository.deleteEmitter(receiverId, emitter);
        });
        emitter.onTimeout(() -> {
            log.info("SSE 타임 아웃 : {}", receiverId);

            // onComplete 호출 , delete 해도 어차피 onComplete 호출
            emitter.complete();
        });
        emitter.onError((e) -> {
            log.warn("SSE 에러 : {}", receiverId, e);

            emitter.complete();
        });

        sseEmitterRepository.createEmitter(receiverId, emitter);

        try {
            emitter.send(SseEmitter.event().name("connect").data("connected"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }

        if(lastEventId != null) {
            List<Notification> unReadList = notificationRepository
                    .findByReceiverIdAndNotificationIdGreaterThanOrderByNotificationIdAsc(receiverId, lastEventId);

            for(Notification n : unReadList) {

                String senderNickname = null;
                if(n.getSenderId() != null) {

                    // TODO : authService로직으로 가기
                    senderNickname = authRepository.findById(n.getSenderId())
                            .map(AuthEntity::getNickname)
                            .orElse("알 수 없음");
                }

                NotificationResponse unReadPayload = notificationConverter
                        .toResponse(n, senderNickname);

                send(receiverId, n.getNotificationId(), "unread", unReadPayload);
            }
        }

        return emitter;

    }

    public void send(Long receiverId,
                           Long eventId,
                           String eventName,
                           Object data
    ) {
        Optional<SseEmitter> emitter = sseEmitterRepository.getEmitter(receiverId);
        if (emitter.isPresent()) {
            try {
                emitter.get().send(SseEmitter.event()
                        .id(String.valueOf(eventId))
                        .name(eventName)
                        .data(data));
            } catch (IOException e) {
                emitter.get().completeWithError(e);
            }
        }
    }
}
