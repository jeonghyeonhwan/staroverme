package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-28

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.domain.auth.entity.EmailVerificationEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.auth.repository.EmailVerificationRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.security.SecureRandom;
import java.time.LocalDateTime;

// 회원가입 이메일 인증
// 메일 큐(MailProducer)는 회원 ID 로 받는 사람을 찾으므로, 아직 회원이 아닌 가입자에게는 직접 발송
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final int CODE_VALID_MINUTES = 5;        // 코드 유효 시간
    private static final int RESEND_INTERVAL_SECONDS = 60;  // 재전송 간격
    private static final int MAX_FAIL_COUNT = 5;            // 코드 입력 실패 허용 횟수
    private static final int SIGNUP_VALID_MINUTES = 30;     // 인증 후 가입을 마쳐야 하는 시간

    private final SecureRandom random = new SecureRandom();

    private final EmailVerificationRepository emailVerificationRepository;
    private final AuthRepository authRepository;
    private final JavaMailSender mailSender;

    private final ApplicationEventPublisher publisher;
    // 회원가입 시, 이메일 인증 코드 발송 (메일 발송 동안 DB 커넥션을 잡지 않도록 트랜잭션으로 묶지 않음)
    public void sendCode(String email) {
        if (authRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        issueAndSend(email, "회원가입");
    }

    // 비밀번호 변경 시, 이메일 인증
    public void sendPasswordCode(String email) {
        if (!authRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_USER);
        }
        issueAndSend(email, "비밀번호 변경");
    }

    // 이메일 전송 공통 로직
    private void issueAndSend(String email, String purpose) {
        // 1. 재전송 간격 확인
        LocalDateTime now = LocalDateTime.now();
        EmailVerificationEntity verification = emailVerificationRepository.findByEmail(email)
                .orElseGet(() -> EmailVerificationEntity.builder().email(email).build());
        if (verification.getSentAt() != null
                && verification.getSentAt().plusSeconds(RESEND_INTERVAL_SECONDS).isAfter(now)) {
            throw new BusinessException(ErrorCode.VERIFICATION_RESEND_LIMIT);
        }

        // 2. 코드 저장
        String code = String.format("%06d", random.nextInt(1_000_000));
        verification.issueCode(code, now, now.plusMinutes(CODE_VALID_MINUTES));
        EmailVerificationEntity saved = emailVerificationRepository.save(verification);

        MailCreateEvent event = MailCreateEvent.builder()
                .mailAddress(email)
                .subject(String.format("[Stars over me] %s 인증 코드",purpose))
                .content("""
                Stars over me %s 인증 코드입니다.
                
                인증 코드 : %s
                
                %d분 안에 %s 화면에 입력해 주세요.
                본인이 요청하지 않았다면 이 메일을 무시하셔도 됩니다.
                """.formatted(purpose, code, CODE_VALID_MINUTES, purpose))
                .build();

        publisher.publishEvent(event);
    }

    // 인증 코드 확인 (예외가 나도 실패 횟수가 저장되어야 해서 트랜잭션으로 묶지 않음)
    public void confirmCode(String email, String code) {
        EmailVerificationEntity verification = emailVerificationRepository.findByEmail(email)
                .filter(entity -> !entity.isExpired())
                .orElseThrow(() -> new BusinessException(ErrorCode.EXPIRED_VERIFICATION_CODE));

        if (verification.getFailCount() >= MAX_FAIL_COUNT) {
            throw new BusinessException(ErrorCode.VERIFICATION_FAIL_LIMIT);
        }

        if (!verification.getCode().equals(code)) {
            verification.increaseFailCount();
            emailVerificationRepository.save(verification);
            throw new BusinessException(ErrorCode.INVALID_VERIFICATION_CODE);
        }

        verification.verify(LocalDateTime.now().plusMinutes(SIGNUP_VALID_MINUTES));
        emailVerificationRepository.save(verification);
        log.info("[이메일 인증] 인증 완료");
    }

    // 가입 시 인증 완료 여부 확인, 사용한 인증 기록은 삭제 (가입이 실패하면 함께 롤백)
    @Transactional
    public void useVerification(String email) {
        EmailVerificationEntity verification = emailVerificationRepository.findByEmail(email)
                .filter(entity -> entity.isVerified() && !entity.isExpired())
                .orElseThrow(() -> new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED));
        emailVerificationRepository.delete(verification);
    }
}
