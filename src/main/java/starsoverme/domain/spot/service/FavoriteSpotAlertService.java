package starsoverme.domain.spot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.repository.FavoriteSpotRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class FavoriteSpotAlertService {

    private final FavoriteSpotRepository favoriteSpotRepository;
    private final ApplicationEventPublisher publisher;

    // 관측 지수 산출이 끝나면 관측지별로 호출한다.
    @Transactional
    public void checkAlert(Long spotId, int score) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        for (FavoriteSpotEntity favorite : favoriteSpotRepository.findAlertTargets(
                spotId, score, now.toLocalDate().atStartOfDay(), NotificationType.SPOT)) {
            favorite.markAlerted(now);
            publisher.publishEvent(NotificationCreatedEvent.builder()
                    .receiverId(favorite.getUserId())
                    .targetId(spotId)
                    .type(NotificationType.SPOT)
                    .build());
        }
    }
}
