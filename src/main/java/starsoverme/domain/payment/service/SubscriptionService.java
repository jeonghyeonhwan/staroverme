package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.payment.converter.PaymentConverter;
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

    private final ApplicationEventPublisher publisher;

    private final SubscriptionLogService subscriptionLogService;

    public static final String CANCELED_REASON = "해지하신 구독의 이용 기간이 끝났습니다.";
    public static final String PAYMENT_FAILED_REASON = "등록된 카드로 자동 결제를 하지 못했습니다. 카드 상태를 확인해 주세요.";

    private static final int REMIND_DAYS = 3; // 만료 며칠 전에 안내할지 (바꾸면 NotificationType 의 문구도 수정)

    // 내 구독 조회
    @Transactional(readOnly = true)
    public SubscriptionResponse getMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        return subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .map(subscription -> PaymentConverter.toSubscriptionResponse(subscription))
                .orElseGet(() -> SubscriptionResponse.builder().subscribed(false).build());
    }

    // 구독 해지
    @Transactional
    public SubscriptionResponse cancelMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 이미 해지했으면 중단 (처음 해지한 시각이 바뀌지 않게 함)
        if (!subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.ALREADY_CANCELED_SUBSCRIPTION);
        }

        subscription.cancelAutoRenewal();

        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.CANCEL, "자동 갱신 해지 신청 (만료일까지 이용 가능)");

        publishNotification(userId, NotificationType.SUBSCRIPTION_CANCELED);
        publishCancelMail(subscription);

        return PaymentConverter.toSubscriptionResponse(subscription);
    }

    @Transactional
    public SubscriptionResponse resumeMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        // 탈퇴 전에 받은 토큰이 남아 있을 수 있어서 회원 상태를 DB에서 확인
        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (user.isWithdrawn()) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }

        // 만료일이 지난 구독은 제외 : 만료 처리가 되기 전이라 아직 ACTIVE일 수 있음
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .filter(found -> found.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 이미 자동 갱신 중이면 되돌릴 것이 없음
        if (subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.NOT_CANCELED_SUBSCRIPTION);
        }

        subscription.resumeAutoRenewal();

        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.RESUME, "구독 다시 시작 (자동 갱신 사용)");

        return PaymentConverter.toSubscriptionResponse(subscription);
    }

    // 해지 안내 메일을 보내 달라고 이벤트로 알림
    private void publishCancelMail(SubscriptionEntity subscription) {
        String lastDay = subscription.getExpiresAt().toLocalDate().minusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));

        String content = """
                구독이 해지되었습니다.

                %s까지 유료 기능을 계속 이용할 수 있으며, 이후에는 자동 결제되지 않고 무료회원으로 바뀝니다.
                그 전에는 '결제 내역 · 구독 관리' 화면에서 구독을 다시 시작할 수 있습니다.
                """.formatted(lastDay);

        publisher.publishEvent(MailCreateEvent.builder()
                .receiverId(subscription.getUserId())
                .subject("[Stars over me] 구독이 해지되었습니다")
                .content(content)
                .build());
    }

    // 만료 안내 메일과 알림을 보내 달라고 이벤트로 알림(스케줄러는 다른 패키지에 있어서 public 처리)
    public void notifyExpired(Long userId, String reason) {
        publishNotification(userId, NotificationType.SUBSCRIPTION_EXPIRED);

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

    // 알림이 실패해도 메일은 계속 보내도록 기록만 남김
    private void publishNotification(Long userId, NotificationType type) {
        try {
            publisher.publishEvent(NotificationCreatedEvent.builder()
                    .receiverId(userId)
                    .type(type)
                    .build());
        } catch (Exception e) {
            log.error("구독 알림 요청 실패 : userId={}, type={}", userId, type, e);
        }
    }

    // 만료일이 정확히 3일 뒤인 구독 목록 ("3일 이내"로 조회하면 매일 반복해서 안내가 감)
    @Transactional(readOnly = true)
    public List<SubscriptionEntity> findSubscriptionsToRemind() {
        LocalDateTime start = LocalDate.now().plusDays(REMIND_DAYS).atStartOfDay();

        return subscriptionRepository.findByStatusAndExpiresAtGreaterThanEqualAndExpiresAtLessThan(
                SubscriptionStatus.ACTIVE, start, start.plusDays(1));
    }

    // 만료 임박 안내 메일과 알림을 보내 달라고 이벤트로 알림. 자동 갱신 중이면 결제 예정, 해지했으면 이용 종료를 안내
    public void notifyExpireSoon(SubscriptionEntity subscription) {
        publishNotification(subscription.getUserId(), subscription.isAutoRenewal()
                ? NotificationType.SUBSCRIPTION_RENEW_SOON
                : NotificationType.SUBSCRIPTION_EXPIRE_SOON);

        LocalDate expireDate = subscription.getExpiresAt().toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd");

        String subject;
        String content;
        if (subscription.isAutoRenewal()) {
            subject = "[Stars over me] 구독 결제 %d일 전 안내".formatted(REMIND_DAYS);
            content = """
                    %s에 등록된 카드로 %,d원이 자동 결제될 예정입니다.

                    계속 이용하지 않으시려면 결제일 전에 '결제 내역 · 구독 관리' 화면에서 해지해 주세요.
                    """.formatted(expireDate.format(formatter), PaymentService.MONTHLY_PRICE);
        } else {
            subject = "[Stars over me] 구독 만료 %d일 전 안내".formatted(REMIND_DAYS);
            content = """
                    해지하신 구독은 %s까지 이용할 수 있으며, 이후에는 무료회원으로 바뀝니다.

                    계속 이용하시려면 그 전에 '결제 내역 · 구독 관리' 화면에서 구독을 다시 시작해 주세요.
                    """.formatted(expireDate.minusDays(1).format(formatter));
        }

        publisher.publishEvent(MailCreateEvent.builder()
                .receiverId(subscription.getUserId())
                .subject(subject)
                .content(content)
                .build());
    }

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

    // 구독 한 건 만료 처리.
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

    @Transactional
    public SubscriptionEntity completeRenewal(Long paymentId, String paymentKey, LocalDateTime paidAt) {
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        SubscriptionEntity subscription = subscriptionRepository.findById(payment.getSubscriptionId()).orElseThrow();

        payment.complete(subscription.getSubscriptionId(), paymentKey, paidAt);
        subscription.renew();

        subscriptionLogService.saveLog(subscription, paymentId,
                SubscriptionLogType.RENEW, "월 구독 자동 갱신 결제 완료");

        return subscription; // 메일에 새 만료일을 적기 위해 돌려줌
    }

    @Transactional
    public void failRenewal(Long paymentId, String failCode, String failMessage) {
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        SubscriptionEntity subscription = subscriptionRepository.findById(payment.getSubscriptionId()).orElseThrow();

        payment.fail(failCode, failMessage);
        expireAndChangeRole(subscription);

        subscriptionLogService.saveLog(subscription, null,
                SubscriptionLogType.EXPIRE, "구독 만료 (자동 결제 실패)");
    }
}