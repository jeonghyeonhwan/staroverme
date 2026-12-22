package starsoverme.domain.admin.converter;

import lombok.NoArgsConstructor;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.post.entity.PostReportEntity;

@NoArgsConstructor
public final class AdminConverter {
    public static PostReportSummaryResponse toPostReportSummaryResponse(PostReportEntity entity) {
        return PostReportSummaryResponse.builder()
                .reportId(entity.getReportId())
                .postTitle(entity.getPost().getTitle())
                .reporterId(entity.getReporter().getUserId())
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
