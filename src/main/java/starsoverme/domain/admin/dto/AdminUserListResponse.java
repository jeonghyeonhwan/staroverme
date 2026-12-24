package starsoverme.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.admin.page.AdminPagination;

import java.util.List;

// 페이지단위 회원 목록 + 페이징 정보
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class AdminUserListResponse {
    private List<AdminUserSummaryResponse> userList;
    private AdminPagination pagination;
}
