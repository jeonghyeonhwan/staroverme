package starsoverme.domain.weather.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WeatherInfoRepository extends JpaRepository<WeatherInfoEntity, Long> {

    List<WeatherInfoEntity> findAllByRegionId(Long regionId);

    Optional<WeatherInfoEntity> findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(
            Long regionId,
            LocalDateTime targetAt
    );
}

