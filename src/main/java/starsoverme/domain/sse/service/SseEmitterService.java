package starsoverme.domain.sse.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import starsoverme.config.sse.SseConfig;
import starsoverme.domain.sse.repository.SseEmitterRepository;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseEmitterService {

    private final SseEmitterRepository sseEmitterRepository;

    public SseEmitter subscribe(Long receiverId) {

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
