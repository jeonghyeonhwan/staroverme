package starsoverme.domain.sse.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import starsoverme.domain.sse.repository.SseEmitterRepository;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class SseEmitterServiceTest {

    private static final Long USER_ID = 1L;

    // 메모리에만 저장하므로 진짜 Repository 사용
    private final SseEmitterRepository sseEmitterRepository = new SseEmitterRepository();
    private final SseEmitterService sseEmitterService = new SseEmitterService(sseEmitterRepository);

    @Test
    @DisplayName("구독 : 반환한 연결을 회원 id 로 저장한다")
    void subscribe() {
        SseEmitter emitter = sseEmitterService.subscribe(USER_ID);

        assertThat(sseEmitterRepository.getEmitter(USER_ID)).containsSame(emitter);
    }

    @Test
    @DisplayName("전송 : 받는 사람의 연결로만 보낸다")
    void send() throws IOException {
        SseEmitter receiver = mock(SseEmitter.class);
        SseEmitter other = mock(SseEmitter.class);
        sseEmitterRepository.createEmitter(USER_ID, receiver);
        sseEmitterRepository.createEmitter(2L, other);

        sseEmitterService.send(USER_ID, 10L, "notification", "내용");

        verify(receiver).send(any(SseEmitter.SseEventBuilder.class));
        verify(other, never()).send(any(SseEmitter.SseEventBuilder.class));
    }

    @Test
    @DisplayName("전송 : 접속하지 않은 회원이면 예외 없이 지나간다")
    void send_notConnected() {
        assertThatCode(() -> sseEmitterService.send(USER_ID, 10L, "notification", "내용"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("전송 : 보내는 중 연결이 끊기면 연결을 종료한다")
    void send_disconnected() throws IOException {
        SseEmitter emitter = mock(SseEmitter.class);
        IOException exception = new IOException("연결 끊김");
        willThrow(exception).given(emitter).send(any(SseEmitter.SseEventBuilder.class));
        sseEmitterRepository.createEmitter(USER_ID, emitter);

        sseEmitterService.send(USER_ID, 10L, "notification", "내용");

        verify(emitter).completeWithError(exception);
    }
}
