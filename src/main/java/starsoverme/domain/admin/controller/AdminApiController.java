package starsoverme.domain.admin.controller;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.service.AdminService;
import starsoverme.domain.post.entity.ReportStatus;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminService adminService;

    // 신고된 게시글 목록 조회
    @GetMapping("/reports")
    public ResponseEntity<PostReportListResponse> getPostReportSummary(
            @RequestParam(required = false) ReportStatus status
            ,@ParameterObject   // swagger
            @PageableDefault(page = 0, size = 7, sort = "reportId", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        // 유효성 검사

        // 페이지 조회
        return ResponseEntity.ok(adminService.getPostReportSummary(status, pageable));
    }
}
