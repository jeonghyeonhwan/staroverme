package starsoverme.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import starsoverme.domain.post.entity.PostReportEntity;
import starsoverme.domain.post.entity.ReportStatus;

import java.time.LocalDateTime;

// 신고된 게시글 목록 中 1개 응답
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class PostReportSummaryResponse {
    private Long reportId;
    private Long post;
    private String postTitle;
    private Long reporterId;
    private String reason;
    private ReportStatus status;
    private LocalDateTime reportedAt;
    private LocalDateTime processedAt;
    private String message;
    private ReportResult result;

}
