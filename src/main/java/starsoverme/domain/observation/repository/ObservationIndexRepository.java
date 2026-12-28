package starsoverme.domain.observation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.observation.entity.ObservationIndexEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ObservationIndexRepository extends JpaRepository<ObservationIndexEntity, Long> {

    List<ObservationIndexEntity> findAllByTargetAtGreaterThanEqual(LocalDateTime targetAt);

    Optional<ObservationIndexEntity> findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(
            Long regionId,
            LocalDateTime targetAt
    );
}
