package starsoverme.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.post.entity.ShootingSettingEntity;

public interface ShootingSettingRepository extends JpaRepository<ShootingSettingEntity, Long> {
}