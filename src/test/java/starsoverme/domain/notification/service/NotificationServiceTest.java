package starsoverme.domain.notification.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;
import starsoverme.domain.notification.type.NotificationType;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    ApplicationEventPublisher publisher;
    @Mock
    NotificationRepository notificationRepository;
    @Mock
    AuthService authService;
    @Mock
    NotificationConverter notificationConverter;
    @InjectMocks
    NotificationService notificationService;

    @Test
    @DisplayName("알림 생성 성공")
    void createNotificationSuccess() {
        // given
        NotificationCreatedEvent event = NotificationCreatedEvent.builder()
                .receiverId(1L)
                .senderId(2L)
                .type(NotificationType.FOLLOW)
                .build();

        given(authService.getNickname(2L))
                .willReturn("회원2");

        NotificationResponse response = NotificationResponse.builder().build();
        given(notificationConverter.toResponse(any(Notification.class), eq("회원2")))
                .willReturn(response);

        // when
        notificationService.create(event);

        // then : 저장된 알림의 내용 확인
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getReceiverId()).isEqualTo(1L);
        assertThat(saved.getSenderId()).isEqualTo(2L);
        assertThat(saved.getType()).isEqualTo(NotificationType.FOLLOW);

        // then : 응답이 발행됐는지 확인
        verify(publisher).publishEvent(response);
    }

    @Test
    @DisplayName("시스템 알림은 보낸 사람 없이 저장되고 닉네임을 조회하지 않는다")
    void createSystemNotification() {
        // given : senderId를 넣지 않음 → null
        NotificationCreatedEvent event = NotificationCreatedEvent.builder()
                .receiverId(1L)
                .type(NotificationType.SUBSCRIPTION)
                .build();

        NotificationResponse response = NotificationResponse.builder().build();
        given(notificationConverter.toResponse(any(Notification.class), isNull()))
                .willReturn(response);

        // when
        notificationService.create(event);

        // then : 저장된 알림의 내용 확인
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getReceiverId()).isEqualTo(1L);
        assertThat(saved.getSenderId()).isNull();
        assertThat(saved.getType()).isEqualTo(NotificationType.SUBSCRIPTION);

        // then : 닉네임은 조회하지 않고, 응답은 발행됐는지 확인
        verify(authService, never()).getNickname(any());
        verify(publisher).publishEvent(response);
    }


    @Test
    @DisplayName("단건 알림 읽음 처리 성공")
    void readNotificationSuccess() {
        // given
        Long receiverId = 1L;
        Long senderId = 2L;
        Long notificationId = 2L;

        Notification notification = Notification.builder()
                .receiverId(receiverId)
                .senderId(senderId)
                .build();

        given(notificationRepository.findById(notificationId))
                .willReturn(Optional.of(notification));

        // when
        notificationService.read(receiverId, notificationId);

        // then
        verify(notificationRepository).findById(notificationId);
    }
}