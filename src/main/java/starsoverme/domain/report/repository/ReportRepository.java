package starsoverme.domain.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.report.entity.ReportEntity;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {
    boolean existsByPost_PostIdAndReporter_UserId(Long postId, Long reporterId);
}