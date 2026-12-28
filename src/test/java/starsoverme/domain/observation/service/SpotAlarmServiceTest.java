package starsoverme.domain.observation.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.observation.entity.ObservationIndexEntity;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.repository.FavoriteSpotRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class SpotAlarmServiceTest {

    private static final Long REGION_ID = 4L;
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 28, 20, 40);
    private static final LocalDateTime RESET_AT = LocalDateTime.of(2026, 12, 28, 12, 0);

    @Mock
    FavoriteSpotRepository favoriteSpotRepository;
    @Mock
    ApplicationEventPublisher publisher;
    @InjectMocks
    SpotAlarmService spotAlarmService;

    @Test
    @DisplayName("알림 : 현재 시각의 점수로 대상을 찾아 발행하고 보낸 시각을 기록한다")
    void sendCurrentAlarm() {
        // given
        FavoriteSpotEntity favorite = FavoriteSpotEntity.builder().userId(6L).spotId(3L).alertScore(60).build();
        given(favoriteSpotRepository.findAlarmTargets(REGION_ID, 70, RESET_AT)).willReturn(List.of(favorite));

        // when
        spotAlarmService.sendCurrentAlarm(List.of(index(LocalDateTime.of(2026, 12, 28, 20, 0), 70)), NOW);

        // then
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        NotificationCreatedEvent event = (NotificationCreatedEvent) captor.getValue();
        assertThat(event.getReceiverId()).isEqualTo(6L);
        assertThat(event.getSenderId()).isNull();
        assertThat(event.getTargetId()).isEqualTo(3L);
        assertThat(event.getType()).isEqualTo(NotificationType.SPOT);
        assertThat(favorite.getLastAlertedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("알림 : 나중 시각의 점수가 높아도 현재 점수로만 판단한다")
    void sendCurrentAlarm_ignoresLaterScore() {
        spotAlarmService.sendCurrentAlarm(List.of(
                index(LocalDateTime.of(2026, 12, 28, 20, 0), 58),
                index(LocalDateTime.of(2026, 12, 29, 4, 0), 95)), NOW);

        verify(favoriteSpotRepository).findAlarmTargets(REGION_ID, 58, RESET_AT);
        verifyNoMoreInteractions(favoriteSpotRepository);
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("알림 : 관측 시간(20시 ~ 4시)이 아니면 점수가 높아도 보내지 않는다")
    void sendCurrentAlarm_daytime() {
        spotAlarmService.sendCurrentAlarm(
                List.of(index(LocalDateTime.of(2026, 12, 28, 14, 0), 95)),
                LocalDateTime.of(2026, 12, 28, 14, 40));

        verifyNoInteractions(favoriteSpotRepository, publisher);
    }

    @Test
    @DisplayName("알림 : 새벽에 실행되면 전날 낮 12시 이후에 보낸 알림도 같은 밤으로 본다")
    void sendCurrentAlarm_dawn() {
        spotAlarmService.sendCurrentAlarm(
                List.of(index(LocalDateTime.of(2026, 12, 29, 2, 0), 85)),
                LocalDateTime.of(2026, 12, 29, 2, 40));

        verify(favoriteSpotRepository).findAlarmTargets(REGION_ID, 85, RESET_AT);
        verifyNoInteractions(publisher);
    }

    private ObservationIndexEntity index(LocalDateTime targetAt, int score) {
        return ObservationIndexEntity.builder().regionId(REGION_ID).targetAt(targetAt).score(score).build();
    }
}
