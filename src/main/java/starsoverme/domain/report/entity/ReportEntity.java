package starsoverme.domain.report.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.admin.dto.ReportResult;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.entity.PostEntity;

import java.time.LocalDateTime;

@Entity
@Table(name = "post_report")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private PostEntity post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private AuthEntity reporter;

    @Column(nullable = false, length = 300)
    private String reason;

    @Column(length = 300)   // 박도영
    private String message;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ReportResult result;    // DELETE, KEEP

    @Enumerated(EnumType.STRING)
    private ReportStatus status;

    private LocalDateTime reportedAt;
    private LocalDateTime processedAt;

    @Builder
    private ReportEntity(
            PostEntity post,
            AuthEntity reporter,
            String reason
    ) {
        this.post = post;
        this.reporter = reporter;
        this.reason = reason;
        this.status = ReportStatus.PENDING;
        this.reportedAt = LocalDateTime.now();
    }

    // 게시글 처리 완료(후처리) - 박도영
    public void completeReportProcess(String message, ReportResult result) {
        this.status = ReportStatus.DONE;
        this.processedAt = LocalDateTime.now();
        this.message = message;
        this.result = result;
    }

    // 처리하기 버튼 클릭 시 '처리중'으로 변경 - 박도영
    public void startReportProcess() {
        this.status = ReportStatus.IN_PROGRESS;
    }
}