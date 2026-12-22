package starsoverme.domain.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import starsoverme.domain.admin.converter.AdminConverter;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.admin.page.AdminPagination;
import starsoverme.domain.admin.repository.AdminRepository;
import starsoverme.domain.post.entity.PostReportEntity;
import starsoverme.domain.post.entity.ReportStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;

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
