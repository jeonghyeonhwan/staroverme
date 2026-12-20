package starsoverme.domain.sse.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import starsoverme.domain.sse.service.SseEmitterService;

@RestController
@RequiredArgsConstructor
public class SseEmitterController {

    private final SseEmitterService sseEmitterService;

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(
            @RequestParam
            Long userId,
            @RequestHeader(value = "Last-Event-ID", required = false)
            Long lastEventId
    ) {
        return sseEmitterService.subscribe(userId, lastEventId);
    }

}
