package starsoverme.domain.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.common.event.MailCreateEvent;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test")
public class MailTestController {

    private final ApplicationEventPublisher publisher;

    @PostMapping("/mail/{receiverId}")
    public String sendTestMail(@PathVariable Long receiverId) {
        publisher.publishEvent(MailCreateEvent.builder()
                .receiverId(receiverId)
                .subject("테스트 메일")
                .content("Stars Over Me 메일 발송 테스트입니다.")
                .build());
        return "ok";
    }
}