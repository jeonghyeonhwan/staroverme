package starsoverme.domain.payment.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.payment.service.PaymentCheckService;

// 작성자 : 조성식, 작성일 : 2026-12-26
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentCheckScheduler {
    private final PaymentCheckService paymentCheckService;

    // 서버가 켜질 때 한 번, 그 뒤로는 끝나고 10분마다 실행 (단위 : 밀리초)
    @Scheduled(fixedDelay = 10 * 60 * 1000)
    public void checkPayments() {
        for (Long paymentId : paymentCheckService.findPendingPaymentIds()) {
            try {
                paymentCheckService.checkPayment(paymentId);
            } catch (Exception e) {
                // 한 건이 실패해도 나머지는 계속 확인
                log.error("결제 확인 실패 : paymentId={}, 오류 종류={}", paymentId, e.getClass().getSimpleName());
            }
        }
    }
}
