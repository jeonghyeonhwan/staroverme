package starsoverme.domain.light.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.light.entity.LightPollutionEntity;

import java.util.Optional;

public interface LightPollutionRepository extends JpaRepository<LightPollutionEntity, Long> {

    Optional<LightPollutionEntity> findByRegionId(Long regionId);
}
