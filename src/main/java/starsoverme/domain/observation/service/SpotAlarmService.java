package starsoverme.domain.observation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.observation.entity.ObservationIndexEntity;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.repository.FavoriteSpotRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpotAlarmService {

    // 관측 시간 : 20시 ~ 다음날 4시
    private static final LocalTime NIGHT_START = LocalTime.of(20, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(4, 0);

    private final FavoriteSpotRepository favoriteSpotRepository;
    private final ApplicationEventPublisher publisher;

    // 현재 시각의 관측지수가 기준 점수 이상인 관심 관측지를 등록한 회원에게 알림 (관측 시간에만, 하룻밤에 한 번)
    @Transactional
    public void sendCurrentAlarm(List<ObservationIndexEntity> indexList, LocalDateTime now) {
        LocalDateTime currentHour = now.truncatedTo(ChronoUnit.HOURS);
        LocalTime currentTime = currentHour.toLocalTime();
        if (currentTime.isBefore(NIGHT_START) && currentTime.isAfter(NIGHT_END)) {
            return;
        }

        // 낮 12시를 기준으로 하룻밤을 나눔 (새벽에 실행되면 어제 시작한 밤)
        LocalDate nightDate = now.getHour() < 12 ? now.toLocalDate().minusDays(1) : now.toLocalDate();
        LocalDateTime alarmResetAt = nightDate.atTime(LocalTime.NOON);

        int count = 0;
        for (ObservationIndexEntity index : indexList) {
            if (!index.getTargetAt().equals(currentHour)) {
                continue;
            }

            for (FavoriteSpotEntity favorite : favoriteSpotRepository
                    .findAlarmTargets(index.getRegionId(), index.getScore(), alarmResetAt)) {
                publisher.publishEvent(NotificationCreatedEvent.builder()
                        .receiverId(favorite.getUserId())
                        .targetId(favorite.getSpotId())
                        .type(NotificationType.SPOT)
                        .build());
                favorite.markAlerted(now);
                count++;
            }
        }
        log.info("[관심 관측지 알림] {}건 발행", count);
    }
}
