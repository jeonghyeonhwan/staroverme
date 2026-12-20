package starsoverme.domain.sse.repository;

import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SseEmitterRepository {
    public final Map<Long, SseEmitter> emitterMap = new ConcurrentHashMap<>();

    public void createEmitter(Long userId, SseEmitter emitter) {
        emitterMap.put(userId, emitter);
    }

    public void deleteEmitter(Long userId, SseEmitter emitter) {
        emitterMap.remove(userId, emitter);
    }
}
