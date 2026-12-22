package starsoverme.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.admin.page.AdminPagination;

import java.util.List;

// 페이지단위 신고된 게시글 목록 + 페이징 정보
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class PostReportListResponse {
    private List<PostReportSummaryResponse> postReportList;
    private AdminPagination pagination;
}
