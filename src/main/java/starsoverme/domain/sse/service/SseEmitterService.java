package starsoverme.domain.sse.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import starsoverme.config.sse.SseConfig;
import starsoverme.domain.sse.repository.SseEmitterRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseEmitterService {

    private final SseEmitterRepository sseEmitterRepository;

    public SseEmitter subscribe(Long userId, Long lastEventId) {
        SseEmitter emitter = new SseEmitter(SseConfig.DEFAULT_TIME);

        emitter.onCompletion(() -> {
            log.info("SSE 연결 종료 : {}", userId);

            sseEmitterRepository.deleteEmitter(userId, emitter);
        });
        emitter.onTimeout(() -> {
            log.info("SSE 타임 아웃 : {}", userId);

            // onComplete 호출 , delete 해도 어차피 onComplete 호출
            emitter.complete();
        });
        emitter.onError((e) -> {
            log.warn("SSE 에러 : {}", userId, e);

            emitter.complete();
        });

        sseEmitterRepository.createEmitter(userId, emitter);

        return null;

    }

    public SseEmitter send(Long userId, Long lastEventId, SseEmitter emitter) {
        return null;
    }
}
