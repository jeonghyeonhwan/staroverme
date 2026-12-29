package starsoverme.domain.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.report.entity.ReportEntity;

import java.util.List;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {
    boolean existsByPost_PostIdAndReporter_UserId(Long postId, Long reporterId);

    // 신고자가 신고한 게시글들의 신고 내역 조회 (신고 처리 알림 문구용)
    List<ReportEntity> findByReporter_UserIdAndPost_PostIdIn(Long reporterId, List<Long> postIdList);
}