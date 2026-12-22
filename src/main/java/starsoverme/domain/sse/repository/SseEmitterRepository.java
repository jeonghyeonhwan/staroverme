package starsoverme.domain.sse.repository;

import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SseEmitterRepository {
    private final Map<Long, SseEmitter> emitterMap = new ConcurrentHashMap<>();

    public void createEmitter(Long userId, SseEmitter emitter) {
        emitterMap.put(userId, emitter);
    }

    public void deleteEmitter(Long userId, SseEmitter emitter) {
        emitterMap.remove(userId, emitter);
    }

    public Optional<SseEmitter> getEmitter(Long userId) {
        return Optional.ofNullable(emitterMap.get(userId));
    }
}
