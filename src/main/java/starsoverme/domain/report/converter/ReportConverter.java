package starsoverme.domain.report.converter;

import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.report.dto.ReportRequest;
import starsoverme.domain.report.entity.ReportEntity;

public final class ReportConverter {
    private ReportConverter() {
    }

    public static ReportEntity toReportEntity(
            ReportRequest request,
            PostEntity post,
            AuthEntity reporter
    ) {
        return ReportEntity.builder()
                .post(post)
                .reporter(reporter)
                .reason(request.getReason().trim())
                .build();
    }
}