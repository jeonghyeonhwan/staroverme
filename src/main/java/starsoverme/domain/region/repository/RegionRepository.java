package starsoverme.domain.region.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.region.entity.RegionEntity;

import java.util.Optional;

public interface RegionRepository extends JpaRepository<RegionEntity, Long> {

    Optional<RegionEntity> findFirstByRegionName(String regionName);
}
