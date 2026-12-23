package starsoverme.domain.admin.converter;

import lombok.NoArgsConstructor;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.report.entity.ReportEntity;

@NoArgsConstructor
public final class AdminConverter {
    public static PostReportSummaryResponse toPostReportSummaryResponse(ReportEntity entity) {
        return PostReportSummaryResponse.builder()
                .reportId(entity.getReportId())
                .postTitle(entity.getPost().getTitle())
                .reporterId(entity.getReporter().getUserId())
                .post(entity.getPost().getPostId())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .reportedAt(entity.getReportedAt())
                .processedAt(entity.getProcessedAt())
                .build();
    }
}
