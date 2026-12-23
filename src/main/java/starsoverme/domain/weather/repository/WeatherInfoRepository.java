package starsoverme.domain.weather.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.util.List;

public interface WeatherInfoRepository extends JpaRepository<WeatherInfoEntity, Long> {

    List<WeatherInfoEntity> findAllByRegionId(Long regionId);
}