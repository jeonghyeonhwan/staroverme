package starsoverme.domain.report.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.service.PostService;
import starsoverme.domain.report.converter.ReportConverter;
import starsoverme.domain.report.dto.ReportRequest;
import starsoverme.domain.report.repository.ReportRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final AuthRepository authRepository;
    private final PostService postService;

    @Transactional
    public void reportPost(
            Long postId,
            ReportRequest request,
            Long loginUserId
    ) {
        // 1. 로그인 확인 + 게시글 조회
        postService.requireLogin(loginUserId);
        PostEntity post = postService.getViewablePost(postId, loginUserId);

        // 2. 2번 신고 금지 처리
        if (reportRepository.existsByPost_PostIdAndReporter_UserId(postId, loginUserId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_REPORT);
        }

        // 3. 신고 저장
        AuthEntity reporter = authRepository.getReferenceById(loginUserId);
        reportRepository.save(ReportConverter.toReportEntity(request, post, reporter));
    }
}