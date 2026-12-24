package starsoverme.domain.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.entity.ReportStatus;

import java.util.List;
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

    // 한 게시글이 여러 번 신고돼도 1개로 셈
    @Query("""
            SELECT p.user.userId AS userId,
                   COUNT(DISTINCT  p.postId) AS postCount,
                   COUNT(DISTINCT r.post.postId) AS reportedPostCount
            FROM PostEntity p
            LEFT JOIN ReportEntity r ON r.post = p
            WHERE p.user.userId IN :userIds
            GROUP BY p.user.userId
            """)
    List<UserPostCount> countPostsByUserIds(@Param("userIds") List<Long> userIds);

    // countPostsByUserIds 결과 1줄
    interface UserPostCount {
        Long getUserId();

        Long getPostCount();

        Long getReportedPostCount();
    }
}
