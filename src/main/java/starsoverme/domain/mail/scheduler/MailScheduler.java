package starsoverme.domain.mail.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.mail.service.MailService;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailScheduler {

    private final MailService mailService;

    @Scheduled(fixedDelay = 10 * 60 * 1000)
    public void resendUnsentMails() {
        List<Long> mailIds = mailService.findUnsentMailIds();

        if (mailIds.isEmpty()) {
            return;
        }

        log.info("메일 재전송 시작 : {}건", mailIds.size());

        for (Long mailId : mailIds) {
            try {
                mailService.resend(mailId);
            } catch (Exception e) {
                log.error("메일 재전송 실패 : {}", mailId, e);
            }
        }
    }
}
