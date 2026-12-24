package starsoverme.domain.mail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.mail.converter.MailConverter;
import starsoverme.domain.mail.dto.MailMessage;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.repository.MailRepository;
import starsoverme.domain.mail.type.MailStatus;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class MailService {

    private final MailRepository mailRepository;
    private final MailConverter mailConverter;
    private final ApplicationEventPublisher publisher;


    @Transactional
    public void create(MailEntity mailEntity) {
        mailRepository.save(mailEntity);

        MailMessage mailMessage = mailConverter.toMailMessage(mailEntity);

        publisher.publishEvent(mailMessage);
    }

    @Transactional
    public void changeStatus(Long mailId, MailStatus status) {
        mailRepository.findById(mailId)
                .ifPresent(mail -> mail.changeMailStatus(status));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void publishFailed(Long mailId) {
        mailRepository.updateStatusWhen(mailId, MailStatus.PENDING, MailStatus.FAILED);
    }

    @Transactional
    public void sendFailed(Long mailId) {
        mailRepository.updateStatusWhen(mailId, MailStatus.SENDING, MailStatus.FAILED);
    }

    public MailEntity getMailById(Long mailId) {
        return mailRepository.findById(mailId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MAIL));
    }

    @Transactional(readOnly = true)
    public List<Long> findUnsentMailIds() {
        List<MailStatus> statusList = List.of(MailStatus.PENDING, MailStatus.FAILED);
        LocalDateTime before = LocalDateTime.now().minusMinutes(10);

        return mailRepository.findUnsentMailId(statusList, before);
    }

    @Transactional
    public void resend(Long mailId) {

        MailEntity mailEntity = getMailById(mailId);

        if(mailEntity.getStatus().equals(MailStatus.SENDING) || mailEntity.getStatus().equals(MailStatus.SENT)) {
            return;
        }

        mailEntity.prepareResend();

        MailMessage mailMessage = mailConverter.toMailMessage(mailEntity);

        publisher.publishEvent(mailMessage);
    }
}
