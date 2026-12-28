package starsoverme.domain.astro.service;
// 작성자 : 박도영, 작성일 : 2026-12-28

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.astro.client.AstroEventClient;
import starsoverme.domain.astro.entity.AstroEventEntity;
import starsoverme.domain.astro.repository.AstroEventRepository;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.type.NotificationType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AstroEventServiceTest {

    @Mock
    AstroEventClient astroEventClient;
    @Mock
    AstroEventRepository astroEventRepository;
    @Mock
    AuthService authService;
    @Mock
    ApplicationEventPublisher publisher;
    @InjectMocks
    AstroEventService astroEventService;

    @Test
    @DisplayName("알림 : 7일 뒤 하루의 유성우·일식·월식만 유료 회원마다 발행한다")
    void sendAlarm() {
        // given
        givenEvents("망", "사분의자리 유성우 극대기", "개기식의 시작");
        given(authService.findPremiumUserIdList()).willReturn(List.of(1L, 2L));

        // when
        astroEventService.sendAlarm(7, NotificationType.ASTRO_WEEK_BEFORE);

        // then
        LocalDateTime start = LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(7).atStartOfDay();
        verify(astroEventRepository)
                .findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
                        start, start.plusDays(1));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, times(2)).publishEvent(captor.capture());
        assertThat(captor.getAllValues()).map(NotificationCreatedEvent.class::cast)
                .allSatisfy(event -> {
                    assertThat(event.getSenderId()).isNull();
                    assertThat(event.getType()).isEqualTo(NotificationType.ASTRO_WEEK_BEFORE);
                })
                .extracting(NotificationCreatedEvent::getReceiverId).containsExactly(1L, 2L);
    }

    @Test
    @DisplayName("알림 : 국내에서 볼 수 없는 현상뿐이면 보내지 않는다")
    void sendAlarm_notObservable() {
        givenEvents("개기일식(국내 관측 불가)");

        astroEventService.sendAlarm(1, NotificationType.ASTRO_DAY_BEFORE);

        verifyNoInteractions(authService, publisher);
    }

    @Test
    @DisplayName("알림 : 한 회원이 실패해도 다음 회원에게 계속 보낸다")
    void sendAlarm_continuesOnFailure() {
        givenEvents("개기월식");
        given(authService.findPremiumUserIdList()).willReturn(List.of(1L, 2L));
        willThrow(new IllegalStateException()).willDoNothing().given(publisher).publishEvent(any(Object.class));

        astroEventService.sendAlarm(1, NotificationType.ASTRO_DAY_BEFORE);

        verify(publisher, times(2)).publishEvent(any(Object.class));
    }

    @Test
    @DisplayName("일별 : 오늘 현상이 있으면 '오늘'로 표시하고 부가 설명은 뺀다")
    void findDailyEventText_today() {
        LocalDateTime today = LocalDate.now(ZoneId.of("Asia/Seoul")).atStartOfDay();
        givenDailyEvents(
                eventOf("망", today.plusHours(3)),
                eventOf("사자자리 유성우 극대기(ZHR=15) (IMO 기준)", today.plusHours(8)),
                eventOf("상현", today.plusDays(2)));

        assertThat(astroEventService.findDailyEventText()).contains("오늘 망 · 사자자리 유성우 극대기");
    }

    @Test
    @DisplayName("일별 : 오늘 현상이 없으면 가장 가까운 날의 현상을 날짜와 함께 표시한다")
    void findDailyEventText_upcoming() {
        LocalDateTime target = LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(3).atStartOfDay();
        givenDailyEvents(eventOf("개기일식(국내 관측 불가)", target), eventOf("상현", target.plusDays(1)));

        assertThat(astroEventService.findDailyEventText()).contains(
                "%d월 %d일 개기일식(국내 관측 불가)".formatted(target.getMonthValue(), target.getDayOfMonth()));
    }

    @Test
    @DisplayName("일별 : 예정된 현상이 없으면 빈 값을 반환한다")
    void findDailyEventText_empty() {
        givenDailyEvents();

        assertThat(astroEventService.findDailyEventText()).isEmpty();
    }

    private AstroEventEntity eventOf(String name, LocalDateTime occurredAt) {
        return AstroEventEntity.builder().eventName(name).occurredAt(occurredAt).build();
    }

    private void givenDailyEvents(AstroEventEntity... events) {
        given(astroEventRepository
                .findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(any(), any()))
                .willReturn(List.of(events));
    }

    private void givenEvents(String... names) {
        given(astroEventRepository
                .findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(any(), any()))
                .willReturn(Arrays.stream(names)
                        .map(name -> AstroEventEntity.builder().eventName(name).build())
                        .toList());
    }
}
