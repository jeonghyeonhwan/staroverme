package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.dto.BillingPaymentRequest;
import starsoverme.domain.payment.dto.BillingPaymentResponse;
import starsoverme.domain.payment.dto.TossErrorResponse;
import starsoverme.domain.payment.entity.BillingKeyEntity;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionStatus;
import starsoverme.domain.payment.repository.BillingKeyRepository;
import starsoverme.domain.payment.repository.PaymentRepository;
import starsoverme.domain.payment.repository.SubscriptionRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

// 작성자 : 조성식, 작성일 : 2026-12-26
// 구독 한 건의 자동 갱신 결제
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionRenewalService {
    private final TossPaymentClient tossPaymentClient;
    private final BillingKeyRepository billingKeyRepository;
    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionService subscriptionService;
    private final PaymentService paymentService;
    private final AuthRepository authRepository;   // 회원의 탈퇴 여부를 확인할 때 사용

    public void renewSubscription(Long subscriptionId) {
        // 목록을 조회한 뒤에 해지했을 수 있어서 한 번 더 확인
        SubscriptionEntity subscription = subscriptionRepository.findById(subscriptionId).orElseThrow();
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE || !subscription.isAutoRenewal()) {
            return;
        }
        // 구독한 회원을 조회
        AuthEntity user = authRepository.findById(subscription.getUserId()).orElseThrow();
        // 탈퇴한 회원이면 결제하지 않고 자동 갱신을 끔
        if (user.isWithdrawn()) {
            subscription.cancelAutoRenewal();
            subscriptionRepository.save(subscription);   // 이 메서드에는 @Transactional이 없어서 직접 저장해야 함
            log.warn("[자동 갱신 중단] 탈퇴한 회원 : subscriptionId={}", subscriptionId);
            return;   // 여기서 끝나므로 토스에 결제를 요청하지 않음
        }
        BillingKeyEntity billingKey = billingKeyRepository.findById(subscription.getBillingKeyId()).orElseThrow();

        // 같은 달에는 항상 같은 주문번호 → 이미 있으면 결제하지 않음 (두 번 결제 방지)
        String expireDate = subscription.getExpiresAt().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String orderId = "renew-" + expireDate + "-" + billingKey.getCustomerKey();
        if (paymentRepository.existsByOrderId(orderId)) {
            log.warn("[자동 갱신 건너뜀] 이미 결제를 시도함 : orderId={}", orderId);
            return;
        }

        // 결제를 요청하기 전에 READY로 저장
        PaymentEntity payment = paymentRepository.save(PaymentEntity.builder()
                .subscriptionId(subscriptionId)
                .userId(subscription.getUserId())
                .orderId(orderId)
                .description(PaymentService.ORDER_NAME)
                .amount(PaymentService.MONTHLY_PRICE)
                .autoRenewal(true)
                .build());

        BillingPaymentRequest request = BillingPaymentRequest.builder()
                .customerKey(billingKey.getCustomerKey())
                .amount(PaymentService.MONTHLY_PRICE)
                .orderId(orderId)
                .orderName(PaymentService.ORDER_NAME)
                .build();

        String paymentKey;
        LocalDateTime paidAt;
        try {
            BillingPaymentResponse result = tossPaymentClient.payWithBillingKey(billingKey.getBillingKey(), request);
            paymentKey = result.getPaymentKey();
            paidAt = OffsetDateTime.parse(result.getApprovedAt()).toLocalDateTime();
        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            // 401 : 우리 토스 키가 잘못됨, 429 : 요청이 너무 많음
            // 회원의 카드 문제가 아니므로 만료시키지 않고, 기록을 지워 다음 실행 때 다시 시도
            if (status == 401 || status == 429) {
                paymentRepository.delete(payment);
                log.error("[자동 갱신 보류] orderId={}, 상태 코드={}", orderId, status);
                return;
            }

            // 그 외 4xx : 결제되지 않은 것이 확실함 → 실패로 저장하고 구독 만료
            TossErrorResponse error = e.getResponseBodyAs(TossErrorResponse.class);
            subscriptionService.failRenewal(payment.getPaymentId(), error.getCode(), error.getMessage());

            subscriptionService.notifyExpired(payment.getUserId(), SubscriptionService.PAYMENT_FAILED_REASON);

            log.warn("[자동 갱신 실패] orderId={}, code={}", orderId, error.getCode());
            return;
        } catch (RuntimeException e) {
            // 5xx, 타임아웃, 빈 응답 : 결제됐는지 알 수 없음 → READY로 둠
            // e는 로그에 남기지 않음 : 주소에 빌링키가 들어 있을 수 있음
            log.error("[자동 갱신 결과 확인 필요] orderId={}, 오류 종류={}", orderId, e.getClass().getSimpleName());
            return;
        }

        // 성공 처리 후 결제 완료 메일 요청
        // 위에서 조회한 subscription에는 예전 만료일이 있으므로, 돌려받은 renewed를 사용
        SubscriptionEntity renewed = subscriptionService.completeRenewal(payment.getPaymentId(), paymentKey, paidAt);
        paymentService.notifyPaymentCompleted(payment, renewed);
        log.info("[자동 갱신 성공] orderId={}", orderId);
    }
}