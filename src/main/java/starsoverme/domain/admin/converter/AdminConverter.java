package starsoverme.domain.admin.converter;

import lombok.NoArgsConstructor;
import starsoverme.domain.admin.dto.AdminUserSummaryResponse;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.post.entity.PostReportEntity;

@NoArgsConstructor
public final class AdminConverter {

    public static AdminUserSummaryResponse toAdminUserSummaryResponse(AuthEntity entity) {
        return AdminUserSummaryResponse.builder()
                .userId(entity.getUserId())
                .nickname(entity.getNickname())
                .email(entity.getEmail())
                .role(entity.getRole())
                .status(entity.getStatus())
                .suspendReason(entity.getSuspendReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }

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
