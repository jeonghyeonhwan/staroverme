package starsoverme.domain.spot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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

    // 관측지수 알림 대상 : 점수가 기준 이상이고, 기준 시각 이후 알림을 보낸 적 없는 유료 회원의 관심 관측지
    @Query("""
            select f from FavoriteSpotEntity f
            join ObservationSpotEntity s on s.spotId = f.spotId
            join AuthEntity u on u.userId = f.userId
            where s.regionId = :regionId
            and f.alertScore <= :score
            and (f.lastAlertedAt is null or f.lastAlertedAt < :alarmResetAt)
            and u.status = 'ACTIVE'
            and u.role in ('PREMIUM', 'ADMIN')
            """)
    List<FavoriteSpotEntity> findAlarmTargets(
            Long regionId,
            int score,
            LocalDateTime alarmResetAt
    );
}
