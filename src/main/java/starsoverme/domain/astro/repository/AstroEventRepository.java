package starsoverme.domain.astro.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.astro.entity.AstroEventEntity;

import java.time.LocalDateTime;

public interface AstroEventRepository extends JpaRepository<AstroEventEntity, Long> {

    // 기간 내 천문현상이 하나라도 있는지 확인
    boolean existsByOccurredAtGreaterThanEqualAndOccurredAtLessThan(LocalDateTime start, LocalDateTime end);
}
