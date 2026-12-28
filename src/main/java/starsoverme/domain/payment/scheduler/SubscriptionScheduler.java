package starsoverme.domain.payment.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.service.SubscriptionRenewalService;
import starsoverme.domain.payment.service.SubscriptionService;

import java.util.Optional;

// 작성자 : 조성식, 작성일 : 2026-12-26
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionScheduler {
    private final SubscriptionService subscriptionService;
    private final SubscriptionRenewalService subscriptionRenewalService;

    // 매일 0시 10분에 실행 (초 분 시 일 월 요일)
    @Scheduled(cron = "${SUBSCRIPTION_CRON:0 10 0 * * *}", zone = "Asia/Seoul")
    public void expireSubscriptions() {
        for (Long subscriptionId : subscriptionService.findExpiredSubscriptionIds()) {
            try {
                Optional<SubscriptionEntity> expired = subscriptionService.expireSubscription(subscriptionId);
                if (expired.isEmpty()) {
                    continue; // 만료시키지 않았으므로 메일 없이 다음 구독으로
                }
                subscriptionService.notifyExpired(expired.get().getUserId(), SubscriptionService.CANCELED_REASON);

                log.info("구독 만료 처리 : subscriptionId={}", subscriptionId);
            } catch (Exception e) {
                // 한 건이 실패해도 나머지는 계속 처리. 실패한 것은 다음 날 다시 시도됨
                log.error("구독 만료 처리 실패 : subscriptionId={}", subscriptionId, e);
            }
        }
    }

    // 0시 10분, 0시 40분, 1시 10분, 1시 40분에 자동 갱신 결제 (30분 간격으로 4번)
    // 요청 초과(429) 등으로 보류된 결제만 다시 시도됨
    @Scheduled(cron = "${SUBSCRIPTION_CRON:0 10,40 0,1 * * *}", zone = "Asia/Seoul")
    public void renewSubscriptions() {
        for (Long subscriptionId : subscriptionService.findRenewalSubscriptionIds()) {
            try {
                subscriptionRenewalService.renewSubscription(subscriptionId);
            } catch (Exception e) {
                // 결제 오류에는 빌링키가 들어 있을 수 있어서 오류 종류만 남김
                log.error("자동 갱신 처리 실패 : subscriptionId={}, 오류 종류={}",
                        subscriptionId, e.getClass().getSimpleName());
            }
        }
    }

    // 매일 오전 10시에 만료 3일 전 안내 메일과 알림 발송
    @Scheduled(cron = "${SUBSCRIPTION_REMIND_CRON:0 0 10 * * *}", zone = "Asia/Seoul")
    public void remindSubscriptions() {
        for (SubscriptionEntity subscription : subscriptionService.findSubscriptionsToRemind()) {
            try {
                subscriptionService.notifyExpireSoon(subscription);
            } catch (Exception e) {
                // 한 건이 실패해도 나머지는 계속 발송
                log.error("구독 만료 임박 안내 실패 : subscriptionId={}", subscription.getSubscriptionId(), e);
            }
        }
    }
}
