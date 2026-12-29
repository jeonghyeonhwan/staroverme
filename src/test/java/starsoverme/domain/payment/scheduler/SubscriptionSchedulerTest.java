package starsoverme.domain.payment.scheduler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.service.SubscriptionRenewalService;
import starsoverme.domain.payment.service.SubscriptionService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SubscriptionSchedulerTest {

    @Mock
    SubscriptionService subscriptionService;
    @Mock
    SubscriptionRenewalService subscriptionRenewalService;
    @InjectMocks
    SubscriptionScheduler subscriptionScheduler;

    @Test
    @DisplayName("임박 안내 : 한 건이 실패해도 나머지는 계속 보낸다")
    void remindSubscriptions_continueOnFailure() {
        SubscriptionEntity first = SubscriptionEntity.builder().userId(1L).build();
        SubscriptionEntity second = SubscriptionEntity.builder().userId(2L).build();
        given(subscriptionService.findSubscriptionsToRemind()).willReturn(List.of(first, second));
        willThrow(new RuntimeException("실패")).given(subscriptionService).notifyExpireSoon(first);

        subscriptionScheduler.remindSubscriptions();

        verify(subscriptionService).notifyExpireSoon(second);
    }

    @Test
    @DisplayName("서버 시작 : 밀린 구독 만료만 처리하고 자동 결제는 하지 않는다")
    void expireOnStart() {
        SubscriptionEntity subscription = SubscriptionEntity.builder().userId(1L).build();
        given(subscriptionService.findExpiredSubscriptionIds()).willReturn(List.of(10L));
        given(subscriptionService.expireSubscription(10L)).willReturn(Optional.of(subscription));

        new SubscriptionExpireRunner(subscriptionScheduler).run(null);

        verify(subscriptionService).notifyExpired(1L, SubscriptionService.CANCELED_REASON);
        verifyNoInteractions(subscriptionRenewalService);
    }

    @Test
    @DisplayName("서버 시작 : 만료 처리에 실패해도 서버는 켜진다")
    void expireOnStart_fail() {
        willThrow(new RuntimeException("실패")).given(subscriptionService).findExpiredSubscriptionIds();

        assertThatCode(() -> new SubscriptionExpireRunner(subscriptionScheduler).run(null))
                .doesNotThrowAnyException();
    }
}
