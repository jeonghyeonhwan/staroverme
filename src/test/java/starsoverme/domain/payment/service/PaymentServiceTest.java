package starsoverme.domain.payment.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.MailCreateEvent;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.payment.client.TossPaymentClient;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.repository.BillingKeyRepository;
import starsoverme.domain.payment.repository.PaymentRepository;
import starsoverme.domain.payment.repository.SubscriptionRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

// 결제 완료 시 메일과 알림 검증
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    TossPaymentClient tossPaymentClient;
    @Mock
    BillingKeyRepository billingKeyRepository;
    @Mock
    PaymentRepository paymentRepository;
    @Mock
    SubscriptionRepository subscriptionRepository;
    @Mock
    AuthRepository authRepository;
    @Mock
    ApplicationEventPublisher publisher;
    @Mock
    SubscriptionLogService subscriptionLogService;
    @InjectMocks
    PaymentService paymentService;

    @Test
    @DisplayName("첫 결제 완료 : 결제 메일과 구독 시작 알림을 보낸다")
    void notifyPaymentCompleted_first() {
        paymentService.notifyPaymentCompleted(payment(false), subscription());

        List<Object> events = publishedEvents();
        assertThat(events).hasSize(2);
        NotificationCreatedEvent notification = (NotificationCreatedEvent) events.get(0);
        assertThat(notification.getReceiverId()).isEqualTo(USER_ID);
        assertThat(notification.getType()).isEqualTo(NotificationType.SUBSCRIPTION_START);
        assertThat(((MailCreateEvent) events.get(1)).getReceiverId()).isEqualTo(USER_ID);
    }

    @Test
    @DisplayName("자동 갱신 결제 완료 : 메일만 보내고 구독 시작 알림은 보내지 않는다")
    void notifyPaymentCompleted_renewal() {
        paymentService.notifyPaymentCompleted(payment(true), subscription());

        assertThat(publishedEvents()).singleElement().isInstanceOf(MailCreateEvent.class);
    }

    private PaymentEntity payment(boolean autoRenewal) {
        return PaymentEntity.builder()
                .userId(USER_ID)
                .orderId("order")
                .amount(PaymentService.MONTHLY_PRICE)
                .autoRenewal(autoRenewal)
                .build();
    }

    private SubscriptionEntity subscription() {
        return SubscriptionEntity.builder().userId(USER_ID).billingKeyId(1L).build();
    }

    private List<Object> publishedEvents() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, atLeastOnce()).publishEvent(captor.capture());
        return captor.getAllValues();
    }
}
