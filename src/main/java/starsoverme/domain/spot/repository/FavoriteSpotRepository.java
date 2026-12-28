package starsoverme.domain.spot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.entity.ObservationSpotEntity;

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
}
