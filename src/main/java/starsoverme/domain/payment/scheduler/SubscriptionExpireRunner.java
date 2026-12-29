package starsoverme.domain.payment.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// 서버를 켤 때, 꺼져 있는 동안 밀린 구독 만료를 한 번 처리
// 자동 갱신 결제는 돈이 나가므로 여기서 하지 않고 정해진 시간에만 실행
@Slf4j
@Component
@Order(1)   // 시간이 오래 걸리는 날씨 수집보다 먼저
@RequiredArgsConstructor
public class SubscriptionExpireRunner implements ApplicationRunner {

    private final SubscriptionScheduler subscriptionScheduler;

    @Override
    public void run(ApplicationArguments args) {
        try {
            subscriptionScheduler.expireSubscriptions();
        } catch (Exception e) {
            // 실패해도 서버는 켜지고, 다음 0시 10분에 다시 시도됨
            log.error("[시작 시 구독 만료] 실패", e);
        }
    }
}
