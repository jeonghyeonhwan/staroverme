package starsoverme.domain.report.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.report.dto.ReportRequest;
import starsoverme.domain.report.service.ReportService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts/{postId}/reports")
public class ReportController {

    private final ReportService reportService;

    // 게시글 신고
    @PostMapping
    public ResponseEntity<Void> reportPost(
            @PathVariable Long postId,
            @RequestBody @Valid ReportRequest request,
            @AuthenticationPrincipal Long loginUserId
    ) {
        reportService.reportPost(postId, request, loginUserId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}