package starsoverme.domain.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.entity.ReportStatus;
import java.util.Optional;

public interface AdminRepository extends JpaRepository<ReportEntity, Long> {
    // 신고된 페이지 조회
    @EntityGraph(attributePaths = {"post", "reporter"}) // N + 1 방지. 같이 가져오기
    Page<ReportEntity> findAllBy(Pageable pageable);

    // 처리 상태로 1차 선택 후 페이지 조회
    @EntityGraph(attributePaths = {"post", "reporter"})
    Page<ReportEntity> findAllByStatus(ReportStatus status, Pageable pageable);

    // ID & status 일치 값. null 이면 전체 조회
    Optional<ReportEntity> findByReportIdAndStatus(Long reportId, ReportStatus status);

}
