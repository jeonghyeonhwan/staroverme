package starsoverme.domain.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.service.AdminService;
import starsoverme.domain.report.entity.ReportStatus;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminService adminService;

    /*
    샘플 요청
    POST /api/admin/reports/{reportId}/process
    { "result": "DELETE", "message": "확인 후 삭제했습니다." }
     */
    // 게시글 삭제/유지 처리
    @DeleteMapping("/reports")
    public ResponseEntity processReport(@Valid PostReportProcessRequest req){

        if (!adminService.deletePost(req)){
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }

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
