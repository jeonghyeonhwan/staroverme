package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.payment.dto.SubscriptionResponse;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.PaymentStatus;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionLogType;
import starsoverme.domain.payment.entity.SubscriptionStatus;
import starsoverme.domain.payment.repository.PaymentRepository;
import starsoverme.domain.payment.repository.SubscriptionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final AuthRepository authRepository;
    private final PaymentRepository paymentRepository;

    private final ApplicationEventPublisher publisher; // 다른 파트에 이벤트를 보내는 도구 (Spring이 제공)

    private final SubscriptionLogService subscriptionLogService; // 구독 이력을 저장하는 도구

    // 만료 메일에 적을 이유
    public static final String CANCELED_REASON = "해지하신 구독의 이용 기간이 끝났습니다.";
    public static final String PAYMENT_FAILED_REASON = "등록된 카드로 자동 결제를 하지 못했습니다. 카드 상태를 확인해 주세요.";

    // 내 구독 조회
    @Transactional(readOnly = true)
    public SubscriptionResponse getMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        return subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .map(subscription -> toResponse(subscription))
                .orElseGet(() -> SubscriptionResponse.builder().subscribed(false).build());
    }

    // 구독 해지
    @Transactional // 값을 바꾸므로 readOnly를 붙이지 않음
    public SubscriptionResponse cancelMySubscription(Long userId) {
        // 1. 로그인 확인
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        // 2. 이용 중인 구독을 찾음. 없으면 오류
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 3. 이미 해지했으면 중단 (처음 해지한 시각이 바뀌지 않게 함)
        if (!subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.ALREADY_CANCELED_SUBSCRIPTION);
        }

        // 4. 해지. save()가 없어도 메서드가 끝날 때 자동으로 저장됨 (변경 감지)
        subscription.cancelAutoRenewal();

        // 로그 기록
        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.CANCEL, "자동 갱신 해지 신청 (만료일까지 이용 가능)");

        // 해지 안내 메일 요청 (실제 발송은 메일 파트에서 처리)
        publishCancelMail(subscription);

        // 5. 바뀐 구독 상태를 돌려줌
        return toResponse(subscription);
    }

    // 구독 해지 되돌리기
    @Transactional
    public SubscriptionResponse resumeMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        // 만료일이 지난 구독은 제외 : 만료 처리가 되기 전이라 아직 ACTIVE일 수 있음
        // filter : 조건에 맞지 않으면 구독이 없는 것으로 처리
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .filter(found -> found.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 이미 자동 갱신 중이면 되돌릴 것이 없음
        if (subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.NOT_CANCELED_SUBSCRIPTION);
        }

        subscription.resumeAutoRenewal(); // 변경 감지로 자동 저장

        // 로그 기록
        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.RESUME, "구독 다시 시작 (자동 갱신 사용)");

        return toResponse(subscription);
    }

    // 해지 안내 메일을 보내 달라고 이벤트로 알림
    private void publishCancelMail(SubscriptionEntity subscription) {
        // 만료일은 다음 결제일이라서, 이용 마지막 날은 그 전날. 2027-01-24 → 2027.01.24
        String lastDay = subscription.getExpiresAt().toLocalDate().minusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));

        // """ : 여러 줄 글자를 그대로 쓰는 방법. %s 자리에 formatted()의 값이 들어감
        String content = """
                구독이 해지되었습니다.

                %s까지 유료 기능을 계속 이용할 수 있으며, 이후에는 자동 결제되지 않고 무료회원으로 바뀝니다.
                그 전에는 '결제 내역 · 구독 관리' 화면에서 구독을 다시 시작할 수 있습니다.
                """.formatted(lastDay);

        publisher.publishEvent(MailCreateEvent.builder()
                .receiverId(subscription.getUserId()) // 받는 사람. 이메일 주소는 메일 파트가 찾음
                .subject("[Stars over me] 구독이 해지되었습니다")
                .content(content)
                .build());
    }

    // 만료 안내 메일을 보내 달라고 이벤트로 알림
    // 스케줄러는 다른 패키지에 있어서 public
    public void publishExpireMail(Long userId, String reason) {
        try {
            String content = """
                    구독이 만료되었습니다.

                    %s
                    구독 화면에서 언제든 다시 구독할 수 있습니다.
                    """.formatted(reason);

            publisher.publishEvent(MailCreateEvent.builder()
                    .receiverId(userId)
                    .subject("[Stars over me] 구독이 만료되었습니다")
                    .content(content)
                    .build());
        } catch (Exception e) {
            // 만료 처리는 이미 끝났으므로 기록만 남김
            log.error("구독 만료 메일 요청 실패 : userId={}", userId, e);
        }
    }

    // 엔티티 → DTO 변환
    private SubscriptionResponse toResponse(SubscriptionEntity subscription) {
        return SubscriptionResponse.builder()
                .subscribed(true)
                .autoRenewal(subscription.isAutoRenewal())
                //.startedAt(subscription.getStartedAt())
                // 갱신한 적이 있으면 마지막 갱신일부터가 이번 이용 기간
                .startedAt(subscription.getRenewedAt() != null ? subscription.getRenewedAt() : subscription.getStartedAt())
                .expiresAt(subscription.getExpiresAt())
                // 만료되는 날 다음 결제를 함. 해지했다면 다음 결제가 없으므로 null
                .nextPaymentDate(subscription.isAutoRenewal() ? subscription.getExpiresAt() : null)
                .build();
    }

    // 아래는 스케줄러 처리 부분
    // 오늘 만료되는 해지 구독의 번호 목록
    @Transactional(readOnly = true)
    public List<Long> findExpiredSubscriptionIds() {
        // 내일 0시보다 앞 = 만료일이 오늘이거나 이미 지난 구독
        LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();

        return subscriptionRepository
                .findByStatusAndAutoRenewalFalseAndExpiresAtLessThan(SubscriptionStatus.ACTIVE, tomorrow)
                .stream()
                .map(subscription -> subscription.getSubscriptionId())
                .toList();
    }

    /*// 구독 한 건 만료 처리. 구독 상태와 회원 등급이 함께 바뀌거나 함께 취소됨
    @Transactional
    public void expireSubscription(Long subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 목록을 조회한 뒤에 이미 만료됐거나 다시 시작했을 수 있어서 한 번 더 확인
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE || subscription.isAutoRenewal()) {
            return;
        }

        // 자동 결제 결과를 확인하는 중이면 기다림 (결제됐는데 만료되는 것을 막음)
        if (paymentRepository.existsBySubscriptionIdAndStatus(subscriptionId, PaymentStatus.READY)) {
            return;
        }
        //subscription.expire();
        // 유료회원만 무료회원으로 변경 (관리자 권한을 잃지 않게 함)
        //AuthEntity user = authRepository.findById(subscription.getUserId())
        //        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        //if (PaymentService.PREMIUM_ROLE.equals(user.getRole())) {
        //    user.changeRole(PaymentService.FREE_ROLE);
        //}

        expireAndChangeRole(subscription);
    }*/

    // 구독 한 건 만료 처리. 구독 상태와 회원 등급이 함께 바뀌거나 함께 취소됨
    // 만료시켰으면 그 구독을, 건너뛰었으면 빈 값(Optional.empty())을 돌려줌
    @Transactional
    public Optional<SubscriptionEntity> expireSubscription(Long subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 목록을 조회한 뒤에 이미 만료됐거나 다시 시작했을 수 있어서 한 번 더 확인
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE || subscription.isAutoRenewal()) {
            return Optional.empty();
        }

        // 자동 결제 결과를 확인하는 중이면 기다림 (결제됐는데 만료되는 것을 막음)
        if (paymentRepository.existsBySubscriptionIdAndStatus(subscriptionId, PaymentStatus.READY)) {
            return Optional.empty();
        }

        expireAndChangeRole(subscription);

        // 로그 기록
        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.EXPIRE, "구독 만료 (해지 후 이용 기간 종료)");

        return Optional.of(subscription);
    }

    // 구독을 만료시키고 유료회원을 무료회원으로 변경 (관리자는 그대로)
    private void expireAndChangeRole(SubscriptionEntity subscription) {
        subscription.expire();

        AuthEntity user = authRepository.findById(subscription.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (PaymentService.PREMIUM_ROLE.equals(user.getRole())) {
            user.changeRole(PaymentService.FREE_ROLE);
        }
    }

    // 오늘 자동 결제할 구독의 번호 목록
    @Transactional(readOnly = true)
    public List<Long> findRenewalSubscriptionIds() {
        LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();

        return subscriptionRepository
                .findByStatusAndAutoRenewalTrueAndExpiresAtLessThan(SubscriptionStatus.ACTIVE, tomorrow)
                .stream()
                .map(subscription -> subscription.getSubscriptionId())
                .toList();
    }

    // 자동 갱신 성공 : 결제 기록과 만료일이 함께 바뀌거나 함께 취소됨
    @Transactional
    public SubscriptionEntity completeRenewal(Long paymentId, String paymentKey, LocalDateTime paidAt) {
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        SubscriptionEntity subscription = subscriptionRepository.findById(payment.getSubscriptionId()).orElseThrow();

        payment.complete(subscription.getSubscriptionId(), paymentKey, paidAt);
        subscription.renew();

        // 로그 기록
        subscriptionLogService.saveLog(subscription, paymentId,
                SubscriptionLogType.RENEW, "월 구독 자동 갱신 결제 완료");

        return subscription; // 메일에 새 만료일을 적기 위해 돌려줌
    }

    // 자동 갱신 실패 : 결제 기록, 구독, 등급이 함께 바뀜
    @Transactional
    public void failRenewal(Long paymentId, String failCode, String failMessage) {
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        SubscriptionEntity subscription = subscriptionRepository.findById(payment.getSubscriptionId()).orElseThrow();

        payment.fail(failCode, failMessage);
        expireAndChangeRole(subscription);

        // 로그 기록
        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.EXPIRE, "구독 만료 (자동 결제 실패)");
    }
}