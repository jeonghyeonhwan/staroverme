package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.converter.PaymentConverter;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.BillingKeyIssueResponse;
import starsoverme.domain.payment.dto.BillingPaymentRequest;
import starsoverme.domain.payment.dto.BillingPaymentResponse;
import starsoverme.domain.payment.dto.CustomerKeyResponse;
import starsoverme.domain.payment.dto.PaymentHistoryResponse;
import starsoverme.domain.payment.dto.TossErrorResponse;
import starsoverme.domain.payment.entity.BillingKeyEntity;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.PaymentStatus;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionLogType;
import starsoverme.domain.payment.entity.SubscriptionStatus;
import starsoverme.domain.payment.repository.BillingKeyRepository;
import starsoverme.domain.payment.repository.PaymentRepository;
import starsoverme.domain.payment.repository.SubscriptionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

// 작성자 : 조성식, 작성일 : 2026-12-24
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    public static final int MONTHLY_PRICE = 4900;
    static final String ORDER_NAME = "Stars Over Me 월 구독";

    static final String FREE_ROLE = "FREE";
    static final String PREMIUM_ROLE = "PREMIUM";

    private final TossPaymentClient tossPaymentClient;

    private final BillingKeyRepository billingKeyRepository;
    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AuthRepository authRepository;

    private final ApplicationEventPublisher publisher;

    private final SubscriptionLogService subscriptionLogService;

    // 회원의 고객키를 돌려줌. 없으면 새로 만들어 저장
    // 토스를 호출하지 않는 짧은 DB 작업이라 subscribe와 달리 @Transactional을 붙여도 됨
    @Transactional
    public CustomerKeyResponse getOrCreateCustomerKey(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));

        checkNoPendingPayment(userId); // 확인 중인 결제가 있으면 중단 (두 번 결제 방지)

        user.assignCustomerKey(UUID.randomUUID().toString());

        return new CustomerKeyResponse(user.getCustomerKey());
    }

    // 빌링키 발급 -> 첫 결제 -> 구독 시작
    // @Transactional을 붙이지 않음 : 붙이면 결제가 실패했을 때 앞에서 저장한 결제 기록까지 취소됨
    public String subscribe(Long userId, BillingKeyIssueRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        if (subscriptionRepository.existsByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)) {
            throw new BusinessException(ErrorCode.DUPLICATE_SUBSCRIPTION);
        }

        checkNoPendingPayment(userId);

        // 돌아온 고객키가 로그인한 회원의 것인지 확인
        AuthEntity user = authRepository.findById(userId)
                                        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (user.isWithdrawn()) {
            throw new BusinessException(ErrorCode.WITHDRAWN);
        }
        if (!request.getCustomerKey().equals(user.getCustomerKey())) {
            throw new BusinessException(ErrorCode.CUSTOMER_KEY_MISMATCH);
        }

        BillingKeyIssueResponse billing;
        try {
            billing = tossPaymentClient.issueBillingKey(request);
        } catch (RestClientException e) {
            log.warn("[빌링키 발급 실패] userId : {}, 오류 종류 : {}", userId, e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.BILLING_KEY_ISSUE_FAILED);
        }
        BillingKeyEntity billingKey = billingKeyRepository.save(PaymentConverter.toBillingKeyEntity(userId, billing));

        String orderId = UUID.randomUUID().toString();
        PaymentEntity payment = paymentRepository.save(PaymentEntity.builder()
                .userId(userId)
                .orderId(orderId)
                .description(ORDER_NAME)
                .amount(MONTHLY_PRICE)
                .autoRenewal(false)
                .build());

        BillingPaymentRequest paymentRequest = BillingPaymentRequest.builder()
                .customerKey(billing.getCustomerKey())
                .amount(MONTHLY_PRICE)
                .orderId(orderId)
                .orderName(ORDER_NAME)
                .build();
        BillingPaymentResponse result;
        try {
            result = tossPaymentClient.payWithBillingKey(billing.getBillingKey(), paymentRequest);
        } catch (HttpClientErrorException e) {
            // 4xx : 토스가 거절함 → 결제되지 않은 것이 확실하므로 FAILED로 저장
            TossErrorResponse error = e.getResponseBodyAs(TossErrorResponse.class);
            payment.fail(error.getCode(), error.getMessage());
            paymentRepository.save(payment);
            log.warn("[결제 실패] orderId : {}, code : {}", orderId, error.getCode());
            throw new BusinessException(ErrorCode.PAYMENT_FAILED);
        } catch (RestClientException e) {
            // 5xx, 타임아웃 : 결제됐는지 알 수 없음 → FAILED로 바꾸지 않고 READY로 둠
            // e나 e.getMessage()는 로그에 남기지 않음 : 주소에 빌링키가 들어 있을 수 있음
            log.error("[결제 결과 확인 필요] orderId : {}, 오류 종류 : {}", orderId, e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.PAYMENT_RESULT_UNKNOWN);
        }

        SubscriptionEntity subscription = subscriptionRepository.save(SubscriptionEntity.builder()
                .userId(userId)
                .billingKeyId(billingKey.getBillingKeyId())
                .build());

        // 토스는 시각을 "2026-12-24T11:00:00+09:00" 형태의 글자로 줌 → 날짜 타입으로 변환
        LocalDateTime paidAt = OffsetDateTime.parse(result.getApprovedAt()).toLocalDateTime();
        payment.complete(subscription.getSubscriptionId(), result.getPaymentKey(), paidAt);
        paymentRepository.save(payment);

        if (FREE_ROLE.equals(user.getRole())) {
            user.changeRole(PREMIUM_ROLE);
            authRepository.save(user);
        }

        // 구독 이력 저장. 결제는 이미 성공했으므로 이력 오류 때문에 실패로 처리하지 않음
        try {
            subscriptionLogService.saveLog(subscription, payment.getPaymentId(),
                    SubscriptionLogType.PAY, "월 구독 결제 완료");
        } catch (Exception e) {
            log.error("구독 이력 저장 실패 : orderId={}", orderId, e);
        }

        notifyPaymentCompleted(payment, subscription);

        return user.getRole();
    }

    // 결제 완료 메일과 구독 시작 알림을 보내 달라고 이벤트로 알림
    void notifyPaymentCompleted(PaymentEntity payment, SubscriptionEntity subscription) {
        // 자동 갱신은 새로 시작한 것이 아니므로 메일만 보냄
        if (!payment.isAutoRenewal()) {
            publishStartNotification(payment);
        }

        try {
            String nextPaymentDate = subscription.getExpiresAt()
                    .format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));

            String content = """
                    구독해 주셔서 감사합니다. 결제가 완료되었습니다.

                    결제 금액: %,d원
                    다음 결제일: %s

                    매월 등록된 카드로 자동 결제되며, '결제 내역 · 구독 관리' 화면에서 언제든 해지할 수 있습니다.
                    """.formatted(payment.getAmount(), nextPaymentDate);

            publisher.publishEvent(MailCreateEvent.builder()
                    .receiverId(payment.getUserId())
                    .subject("[Stars over me] 구독 결제가 완료되었습니다")
                    .content(content)
                    .build());
        } catch (Exception e) {
            // 결제는 이미 성공했으므로 메일 때문에 실패로 처리하지 않고 기록만 남김
            log.error("결제 완료 메일 요청 실패 : orderId={}", payment.getOrderId(), e);
        }
    }

    private void publishStartNotification(PaymentEntity payment) {
        try {
            publisher.publishEvent(NotificationCreatedEvent.builder()
                    .receiverId(payment.getUserId())
                    .type(NotificationType.SUBSCRIPTION_START)
                    .build());
        } catch (Exception e) {
            // 결제는 이미 성공했으므로 기록만 남기고, 메일은 계속 보냄
            log.error("구독 시작 알림 요청 실패 : orderId={}", payment.getOrderId(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentHistoryResponse> getMyPayments(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        return paymentRepository.findByUserIdOrderByPaymentIdDesc(userId).stream()
                .map(payment -> PaymentConverter.toHistoryResponse(payment))
                .toList();
    }

    // 결과를 확인하는 중인 결제가 있으면 새 결제를 막음
    private void checkNoPendingPayment(Long userId) {
        if (paymentRepository.existsByUserIdAndStatus(userId, PaymentStatus.READY)) {
            throw new BusinessException(ErrorCode.PAYMENT_CHECKING);
        }
    }

    // 나중에 성공으로 확인된 첫 결제 처리.
    @Transactional
    public SubscriptionEntity completeFirstPayment(Long paymentId, String paymentKey, LocalDateTime paidAt) {
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        Long userId = payment.getUserId();

        // 구독까지 만든 뒤 서버가 꺼졌을 수도 있으므로, 이미 있으면 그 구독을 사용
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseGet(() -> {
                    BillingKeyEntity billingKey = billingKeyRepository
                            .findFirstByUserIdOrderByBillingKeyIdDesc(userId).orElseThrow();
                    return subscriptionRepository.save(SubscriptionEntity.builder()
                            .userId(userId)
                            .billingKeyId(billingKey.getBillingKeyId())
                            .build());
                });

        payment.complete(subscription.getSubscriptionId(), paymentKey, paidAt);

        subscriptionLogService.saveLog(subscription, paymentId, SubscriptionLogType.PAY, "월 구독 결제 완료");

        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (FREE_ROLE.equals(user.getRole())) {
            user.changeRole(PREMIUM_ROLE);
        }
        return subscription;
    }
}
