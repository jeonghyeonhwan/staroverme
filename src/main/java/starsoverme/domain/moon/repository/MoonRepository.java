package starsoverme.domain.moon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.time.LocalDateTime;
import java.util.List;

public interface MoonRepository extends JpaRepository<WeatherInfoEntity, Long> {
    // 하루치 날씨 행 조회
    List<WeatherInfoEntity> findAllByTargetAtGreaterThanEqualAndTargetAtLessThan(
            LocalDateTime start, LocalDateTime end);
}
