package starsoverme.domain.moon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.time.LocalDateTime;
import java.util.List;

public interface MoonRepository extends JpaRepository<WeatherInfoEntity, Long> {
    // 기간 내 모든 지역의 날씨 행 조회
    List<WeatherInfoEntity> findAllByTargetAtGreaterThanEqualAndTargetAtLessThan(
            LocalDateTime start, LocalDateTime end);

    // 지역 한 곳의 기간 내 날씨 행 조회
    List<WeatherInfoEntity> findAllByRegionIdAndTargetAtGreaterThanEqualAndTargetAtLessThan(
            Long regionId, LocalDateTime start, LocalDateTime end);
}
