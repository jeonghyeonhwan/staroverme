package starsoverme.domain.astro.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.astro.entity.AstroEventEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AstroEventRepository extends JpaRepository<AstroEventEntity, Long> {

    // 기간 내 천문현상이 하나라도 있는지 확인
    boolean existsByOccurredAtGreaterThanEqualAndOccurredAtLessThan(LocalDateTime start, LocalDateTime end);

    // 월 요약 조회 (occurredAt 은 그 달 1일 0시)
    Optional<AstroEventEntity> findFirstByMonthlyTrueAndOccurredAt(LocalDateTime occurredAt);

    // 기간 내 일별 천문현상 조회 (월 요약 제외)
    List<AstroEventEntity> findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
            LocalDateTime start,
            LocalDateTime end
    );
}
