package starsoverme.domain.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.service.AdminService;
import starsoverme.domain.post.entity.ReportStatus;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminService adminService;

    // 게시글 삭제/유지 처리
    @PostMapping("/reports/{reportId}/process")
    public ResponseEntity processReport(
            @PathVariable Long reportId,
            @RequestBody @Valid PostReportProcessRequest req){

        // 게시글 삭제/유지 처리
        adminService.processReport(req, reportId);


        log.info("[관리자] 게시글 삭제 완료 | reportId : {}", reportId);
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
