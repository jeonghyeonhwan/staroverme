package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.dto.BillingPaymentResponse;
import starsoverme.domain.payment.dto.TossErrorResponse;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.PaymentStatus;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.repository.PaymentRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

// 작성자 : 조성식, 작성일 : 2026-12-26
// 결과를 모르는(READY) 결제를 토스에 다시 확인
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCheckService {
    private static final String NOT_FOUND_PAYMENT = "NOT_FOUND_PAYMENT"; // 토스 오류 코드 : 결제 기록이 없음

    private final TossPaymentClient tossPaymentClient;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;

    // 확인할 결제의 번호 목록. 지금 결제 중인 것을 건드리지 않게 10분이 지난 것만 조회
    public List<Long> findPendingPaymentIds() {
        return paymentRepository
                .findByStatusAndRequestedAtLessThan(PaymentStatus.READY, LocalDateTime.now().minusMinutes(10))
                .stream()
                .map(payment -> payment.getPaymentId())
                .toList();
    }

    public void checkPayment(Long paymentId) {
        // 1. 이미 처리됐으면 중단
        PaymentEntity payment = paymentRepository.findById(paymentId).orElseThrow();
        if (payment.getStatus() != PaymentStatus.READY) {
            return;
        }

        // 2. 토스에 결과 조회
        BillingPaymentResponse result;
        try {
            result = tossPaymentClient.findPayment(payment.getOrderId());
        } catch (HttpClientErrorException e) {
            TossErrorResponse error = e.getResponseBodyAs(TossErrorResponse.class);
            if (e.getStatusCode().value() == 404 && NOT_FOUND_PAYMENT.equals(error.getCode())) {
                handleNotFound(payment);
                return;
            }
            throw e; // 키 오류 등 : READY로 두고 다음에 다시 확인
        }

        // 3. 토스의 결제 상태에 따라 처리
        switch (result.getStatus()) {
            case "DONE" -> complete(payment, result);
            case "ABORTED", "EXPIRED", "CANCELED" -> fail(payment, result.getStatus(), "결제가 완료되지 않았습니다.");
            default -> log.warn("[결제 확인 보류] orderId={}, 토스 상태={}", payment.getOrderId(), result.getStatus());
        }
    }

    // 결제된 것으로 확인됨
    private void complete(PaymentEntity payment, BillingPaymentResponse result) {
        LocalDateTime paidAt = OffsetDateTime.parse(result.getApprovedAt()).toLocalDateTime();

        SubscriptionEntity subscription;
        if (payment.isAutoRenewal()) {
            subscription = subscriptionService.completeRenewal(payment.getPaymentId(), result.getPaymentKey(), paidAt);
        } else {
            subscription = paymentService.completeFirstPayment(
                    payment.getPaymentId(), result.getPaymentKey(), paidAt);
        }
        paymentService.publishPaymentMail(payment, subscription); // 첫 결제와 자동 갱신 모두

        log.info("[결제 확인 : 성공] orderId={}", payment.getOrderId());
    }

    // 토스에 결제 기록이 없음 = 요청이 토스에 도착하지 않음
    private void handleNotFound(PaymentEntity payment) {
        if (payment.isAutoRenewal()) {
            // 회원의 카드 문제가 아니므로 만료시키지 않고, 기록을 지워 다음 날 다시 결제
            paymentRepository.delete(payment);
            log.warn("[결제 확인 : 다시 결제 예정] orderId={}", payment.getOrderId());
            return;
        }
        fail(payment, NOT_FOUND_PAYMENT, "결제가 완료되지 않았습니다.");
    }

    // 결제되지 않은 것으로 확인됨
    private void fail(PaymentEntity payment, String code, String message) {
        if (payment.isAutoRenewal()) {
            subscriptionService.failRenewal(payment.getPaymentId(), code, message);
            // 실패 메일 발송
            subscriptionService.publishExpireMail(payment.getUserId(), SubscriptionService.PAYMENT_FAILED_REASON);
        } else {
            payment.fail(code, message);
            paymentRepository.save(payment); // @Transactional이 없어서 직접 저장
        }
        log.warn("[결제 확인 : 실패] orderId={}, code={}", payment.getOrderId(), code);
    }
}