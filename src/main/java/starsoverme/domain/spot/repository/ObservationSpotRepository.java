package starsoverme.domain.spot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.spot.entity.ObservationSpotEntity;

import java.util.List;
import java.util.Optional;

public interface ObservationSpotRepository extends JpaRepository<ObservationSpotEntity, Long> {

    List<ObservationSpotEntity> findAllByRegionId(Long regionId);
    Optional<ObservationSpotEntity> findByTourContentId(String tourContentId);
}
