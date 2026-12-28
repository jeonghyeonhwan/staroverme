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
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionStatus;
import starsoverme.domain.payment.repository.PaymentRepository;
import starsoverme.domain.payment.repository.SubscriptionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

// 해지, 만료 임박, 만료 시 메일과 알림 검증
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    private static final Long USER_ID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    @Mock
    SubscriptionRepository subscriptionRepository;
    @Mock
    AuthRepository authRepository;
    @Mock
    PaymentRepository paymentRepository;
    @Mock
    ApplicationEventPublisher publisher;
    @Mock
    SubscriptionLogService subscriptionLogService;
    @InjectMocks
    SubscriptionService subscriptionService;

    @Test
    @DisplayName("임박 조회 : 만료일이 3일 뒤 하루에 속하는 이용 중 구독만 찾는다")
    void findSubscriptionsToRemind() {
        // given
        SubscriptionEntity subscription = subscription();
        given(subscriptionRepository.findByStatusAndExpiresAtGreaterThanEqualAndExpiresAtLessThan(
                eq(SubscriptionStatus.ACTIVE), any(), any())).willReturn(List.of(subscription));

        // when
        List<SubscriptionEntity> result = subscriptionService.findSubscriptionsToRemind();

        // then
        assertThat(result).containsExactly(subscription);

        ArgumentCaptor<LocalDateTime> start = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> end = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(subscriptionRepository).findByStatusAndExpiresAtGreaterThanEqualAndExpiresAtLessThan(
                eq(SubscriptionStatus.ACTIVE), start.capture(), end.capture());
        assertThat(start.getValue()).isEqualTo(LocalDate.now().plusDays(3).atStartOfDay());
        assertThat(end.getValue()).isEqualTo(LocalDate.now().plusDays(4).atStartOfDay());
    }

    @Test
    @DisplayName("임박 안내 : 자동 갱신 중이면 결제일과 금액을 안내한다")
    void notifyExpireSoon_autoRenewal() {
        SubscriptionEntity subscription = subscription();

        subscriptionService.notifyExpireSoon(subscription);

        assertNotification(NotificationType.SUBSCRIPTION_RENEW_SOON);
        MailCreateEvent mail = publishedMail();
        assertThat(mail.getReceiverId()).isEqualTo(USER_ID);
        assertThat(mail.getSubject()).contains("결제 3일 전");
        assertThat(mail.getContent())
                .contains(subscription.getExpiresAt().format(FORMATTER))
                .contains("4,900원");
    }

    @Test
    @DisplayName("임박 안내 : 해지했으면 마지막 이용일을 안내하고 결제 문구는 넣지 않는다")
    void notifyExpireSoon_canceled() {
        SubscriptionEntity subscription = subscription();
        subscription.cancelAutoRenewal();

        subscriptionService.notifyExpireSoon(subscription);

        assertNotification(NotificationType.SUBSCRIPTION_EXPIRE_SOON);
        MailCreateEvent mail = publishedMail();
        assertThat(mail.getReceiverId()).isEqualTo(USER_ID);
        assertThat(mail.getSubject()).contains("만료 3일 전");
        assertThat(mail.getContent())
                .contains(subscription.getExpiresAt().minusDays(1).format(FORMATTER))
                .doesNotContain("4,900원");
    }

    @Test
    @DisplayName("해지 : 마지막 이용일을 담은 메일과 알림을 보낸다")
    void cancelMySubscription() {
        SubscriptionEntity subscription = subscription();
        given(subscriptionRepository.findFirstByUserIdAndStatusOrderByExpiresAtDesc(
                USER_ID, SubscriptionStatus.ACTIVE)).willReturn(Optional.of(subscription));

        subscriptionService.cancelMySubscription(USER_ID);

        assertThat(subscription.isAutoRenewal()).isFalse();
        assertNotification(NotificationType.SUBSCRIPTION_CANCELED);
        MailCreateEvent mail = publishedMail();
        assertThat(mail.getReceiverId()).isEqualTo(USER_ID);
        assertThat(mail.getSubject()).contains("해지");
        assertThat(mail.getContent()).contains(subscription.getExpiresAt().minusDays(1).format(FORMATTER));
    }

    @Test
    @DisplayName("만료 : 만료 이유를 담은 메일과 알림을 보낸다")
    void notifyExpired() {
        subscriptionService.notifyExpired(USER_ID, SubscriptionService.CANCELED_REASON);

        assertNotification(NotificationType.SUBSCRIPTION_EXPIRED);
        MailCreateEvent mail = publishedMail();
        assertThat(mail.getReceiverId()).isEqualTo(USER_ID);
        assertThat(mail.getContent()).contains(SubscriptionService.CANCELED_REASON);
    }

    @Test
    @DisplayName("만료 : 알림이 실패해도 메일은 보낸다")
    void notifyExpired_notificationFailed() {
        willThrow(new RuntimeException("실패")).given(publisher).publishEvent(any(NotificationCreatedEvent.class));

        subscriptionService.notifyExpired(USER_ID, SubscriptionService.CANCELED_REASON);

        assertThat(publishedMail().getReceiverId()).isEqualTo(USER_ID);
    }

    private SubscriptionEntity subscription() {
        return SubscriptionEntity.builder().userId(USER_ID).billingKeyId(1L).build();
    }

    // 알림과 메일이 각각 한 번씩 발행되므로 타입으로 골라서 확인
    private void assertNotification(NotificationType type) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, times(2)).publishEvent(captor.capture());
        assertThat(captor.getAllValues())
                .filteredOn(event -> event instanceof NotificationCreatedEvent)
                .singleElement()
                .satisfies(event -> {
                    NotificationCreatedEvent notification = (NotificationCreatedEvent) event;
                    assertThat(notification.getReceiverId()).isEqualTo(USER_ID);
                    assertThat(notification.getType()).isEqualTo(type);
                });
    }

    private MailCreateEvent publishedMail() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, times(2)).publishEvent(captor.capture());
        return captor.getAllValues().stream()
                .filter(event -> event instanceof MailCreateEvent)
                .map(event -> (MailCreateEvent) event)
                .findFirst()
                .orElseThrow();
    }
}
