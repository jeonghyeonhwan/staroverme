package starsoverme.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.post.entity.ReportStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostReportViewRequest {
    private Long reportId;
    private ReportStatus status;
}
