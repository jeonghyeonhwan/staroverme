package starsoverme.domain.observation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.observation.entity.ObservationIndexEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ObservationIndexRepository extends JpaRepository<ObservationIndexEntity, Long> {

    // 기준 시각 이후의 모든 지역 관측지수 조회
    List<ObservationIndexEntity> findAllByTargetAtGreaterThanEqual(LocalDateTime targetAt);

    // 지역 한 곳의 기준 시각 이후 가장 가까운 관측지수 조회
    Optional<ObservationIndexEntity> findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(
            Long regionId,
            LocalDateTime targetAt
    );
}
