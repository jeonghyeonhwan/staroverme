package starsoverme.domain.admin.converter;

import lombok.NoArgsConstructor;
import starsoverme.domain.admin.dto.AdminUserSummaryResponse;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.report.entity.ReportEntity;

@NoArgsConstructor
public final class AdminConverter {
    public static AdminUserSummaryResponse toAdminUserSummaryResponse(
            AuthEntity entity, long postCount, long reportedPostCount) {
        return AdminUserSummaryResponse.builder()
                .userId(entity.getUserId())
                .nickname(entity.getNickname())
                .email(entity.getEmail())
                .role(entity.getRole())
                .status(entity.getStatus())
                .suspendReason(entity.getSuspendReason())
                .createdAt(entity.getCreatedAt())
                .postCount(postCount)
                .reportedPostCount(reportedPostCount)
                .build();
    }

    public static PostReportSummaryResponse toPostReportSummaryResponse(ReportEntity entity) {
        return PostReportSummaryResponse.builder()
                .reportId(entity.getReportId())
                .postTitle(entity.getPost().getTitle())
                .reporterId(entity.getReporter().getUserId())
                .reporterNickname(entity.getReporter().getNickname())
                .post(entity.getPost().getPostId())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .reportedAt(entity.getReportedAt())
                .processedAt(entity.getProcessedAt())
                .message(entity.getMessage())
                .result(entity.getResult())
                .build();
    }
}
