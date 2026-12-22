package starsoverme.domain.admin.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import starsoverme.domain.admin.converter.AdminConverter;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.admin.dto.ReportResult;
import starsoverme.domain.admin.page.AdminPagination;
import starsoverme.domain.admin.repository.AdminRepository;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostReportEntity;
import starsoverme.domain.post.entity.ReportStatus;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final AdminRepository adminRepository;
    private final PostRepository postRepository;

    // TODO 모달에 쓸 게시글/내용/사진 조회

    // TODO 신고자에게 알림 이벤트

    // TODO 신고 처리 시 메시지 저장 & 게시글 상태 변경

    // 단순히 '처리하기' 버튼을 누름으로써, '처리중' 상태로 변환하는 로직
    @Transactional
    public void viewReport(Long reportId) {
        adminRepository.findByReportIdAndStatus(reportId, ReportStatus.PENDING)
                .ifPresent(PostReportEntity::startReportProcess);
    }

    // TODO 게시글 삭제 처리 로직(소프트 삭제)
    @Transactional
    public void processReport(PostReportProcessRequest req, Long reportId) { // req = postId result message
        PostReportEntity reportEntity = adminRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_REPORT));
        // 게시글 아이디가 안 들어온 경우
        if (req.getPostId() == null) {
            throw new BusinessException(ErrorCode.NULL_POST_ID);
        }

        // 게시글이 없는 경우 거절

        // 이미 삭제된 게시글 거절

        // 이미 처리 완료된 신고 거절

        // result(DELETE, KEEP) = KEEP 일 경우. '처리중'상태만 변경 -> '처리완료'
        if (req.getResult() == ReportResult.KEEP) {
            reportEntity.completeReportProcess(req.getMessage(), req.getResult());
            log.info("[관리자] 게시글 KEEP 선택 | reportId : {}", reportId);
            return;
        }

        // result(DELETE, KEEP) = DELETE 일 경우. 삭제 로직
        PostEntity post = postRepository.findById(req.getPostId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_POST));
        post.deleteByAdmin();   // 게시글 상태 = ADMIN_DELETED
        reportEntity.completeReportProcess(req.getMessage(), req.getResult());   // 신고 게시글 상태 = DONE, 안내메시지 저장
        log.info("[관리자] 게시글 DELETE 선택 | reportId : {}", reportId);
    }

    // 신고된 게시글 목록 페이지단위 조회
    public PostReportListResponse getPostReportSummary(ReportStatus status, Pageable pageable) {
        // 신고된 게시글. 상태별 전체 조회. 게시글 status =null/신고접수/처리중/처리완료
        Page<PostReportEntity> reportPageEntity =
                (status == null) ? adminRepository.findAllBy(pageable)
                        : adminRepository.findAllByStatus(status, pageable);

        // 응답용 DTO로 변환
        List<PostReportSummaryResponse> reportList = reportPageEntity.getContent().stream()
                .map(AdminConverter::toPostReportSummaryResponse)
                .toList();

        // 페이지 표시 데이터
        AdminPagination pagination = AdminPagination.builder()
                .page(reportPageEntity.getNumber())
                .size(reportPageEntity.getSize())
                .totalPage(reportPageEntity.getTotalPages())
                .currentElements(reportPageEntity.getNumberOfElements())
                .totalElements(reportPageEntity.getTotalElements())
                .build();

        // 결과 통합 build
        return PostReportListResponse.builder()
                .postReportList(reportList)
                .pagination(pagination)
                .build();

    }

}
