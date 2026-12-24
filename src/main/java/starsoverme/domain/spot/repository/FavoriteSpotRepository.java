package starsoverme.domain.spot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;

import java.util.Optional;

public interface FavoriteSpotRepository extends JpaRepository<FavoriteSpotEntity, Long> {

    Optional<FavoriteSpotEntity> findByUserIdAndSpotId(Long userId, Long spotId);
}