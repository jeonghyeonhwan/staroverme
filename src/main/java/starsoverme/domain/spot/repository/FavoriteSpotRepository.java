package starsoverme.domain.spot.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.entity.ObservationSpotEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FavoriteSpotRepository extends JpaRepository<FavoriteSpotEntity, Long> {

    Optional<FavoriteSpotEntity> findByUserIdAndSpotId(Long userId, Long spotId);

    @Query("""
            select s from FavoriteSpotEntity f
            join ObservationSpotEntity s on s.spotId = f.spotId
            where f.userId = :userId
            order by f.favoriteId desc
            """)
    List<ObservationSpotEntity> findFavoriteSpots(Long userId);

    // 같은 관측지의 동시 판정을 직렬화하고, 해제 후 재등록한 회원도 당일 발송 이력으로 제외한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select f from FavoriteSpotEntity f
            where f.spotId = :spotId and f.alertScore <= :score
              and (f.lastAlertedAt is null or f.lastAlertedAt < :today)
              and exists (select u.userId from AuthEntity u where u.userId = f.userId
                          and u.status = 'ACTIVE' and u.role in ('PREMIUM', 'ADMIN') and u.spotAlarm = true)
              and not exists (select n.notificationId from Notification n where n.receiverId = f.userId
                              and n.targetId = f.spotId and n.type = :type and n.createdAt >= :today)
            order by f.favoriteId
            """)
    List<FavoriteSpotEntity> findAlertTargets(Long spotId, int score, LocalDateTime today, NotificationType type);
}