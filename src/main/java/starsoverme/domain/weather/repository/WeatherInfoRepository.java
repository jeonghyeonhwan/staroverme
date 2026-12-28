package starsoverme.domain.weather.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WeatherInfoRepository extends JpaRepository<WeatherInfoEntity, Long> {

    List<WeatherInfoEntity> findAllByRegionId(Long regionId);

    // 기준 시각 이후의 모든 지역 날씨 조회 (관측지수 계산용)
    List<WeatherInfoEntity> findAllByTargetAtGreaterThanEqual(LocalDateTime targetAt);

    Optional<WeatherInfoEntity> findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(
            Long regionId,
            LocalDateTime targetAt
    );

    // 기간 내에서 월몰 시각이 있는 행 조회
    Optional<WeatherInfoEntity> findFirstByRegionIdAndTargetAtGreaterThanEqualAndTargetAtLessThanAndMoonsetIsNotNull(
            Long regionId,
            LocalDateTime start,
            LocalDateTime end
    );
}

