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

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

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
}
