package starsoverme.domain.admin.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.admin.converter.AdminConverter;
import starsoverme.domain.admin.dto.AdminUserListResponse;
import starsoverme.domain.admin.dto.AdminUserSummaryResponse;
import starsoverme.domain.admin.dto.PostReportListResponse;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.dto.PostReportSummaryResponse;
import starsoverme.domain.admin.dto.ReportResult;
import starsoverme.domain.admin.page.AdminPagination;
import starsoverme.domain.admin.repository.AdminRepository;
import starsoverme.domain.admin.repository.AdminRepository.UserPostCount;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.auth.repository.RefreshTokenRepository;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.entity.ReportStatus;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final AdminRepository adminRepository;
    private final PostRepository postRepository;
    private final AuthRepository authRepository;
    private final ApplicationEventPublisher publisher;
    private final RefreshTokenRepository refreshTokenRepository;

    // ----------------------회원 관리 ---------------------------------
    // 회원 정지 해제
    @Transactional
    public void activeUser(Long userId, String suspendReason) {
        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (!user.getStatus().equals("SUSPENDED")) {
            throw new BusinessException(ErrorCode.NOT_SUSPEND_STATUS);
        }
        user.changeStatus("ACTIVE", suspendReason);
    }

    // 회원 정지 + DB' 리프레시 토큰 삭제
    @Transactional
    public void suspendUser(Long userId, String suspendReason) {
        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));

        if (user.getRole().equals("ADMIN")) {
            throw new BusinessException(ErrorCode.BAD_TARGET);
        }

        // WITHDRAW를 포함한 이유) 탈퇴 유저를 정지/정지 해제하면 ACTIVE가 되므로.
        if (!user.getStatus().equals("ACTIVE")) {
            throw new BusinessException(ErrorCode.ALREADY_SUSPENDED);
        }

        user.changeStatus("SUSPENDED", suspendReason);
        refreshTokenRepository.deleteByUser(user);
    }

    // 유저 목록 페이지단위 조회 (회원의 게시글 수, 신고된 게시글 수 포함)
    public AdminUserListResponse getUserSummary(String keyword, String role, String status, Pageable pageable) {
        Page<AuthEntity> userPage = authRepository.searchUsers(keyword, role, status, pageable);

        // 현재 페이지 회원들의 게시글 수, 신고된 게시글 수
        List<Long> userIds = userPage.getContent().stream().map(AuthEntity::getUserId).toList();
        Map<Long, UserPostCount> countMap = adminRepository.countPostsByUserIds(userIds).stream()
                .collect(Collectors.toMap(UserPostCount::getUserId, Function.identity()));

        List<AdminUserSummaryResponse> userList = userPage.getContent().stream()
                .map(user -> {
                    UserPostCount count = countMap.get(user.getUserId());   // 게시글이 없으면 null
                    return AdminConverter.toAdminUserSummaryResponse(
                            user,
                            count == null ? 0 : count.getPostCount(),
                            count == null ? 0 : count.getReportedPostCount());
                })
                .toList();

        AdminPagination pagination = AdminPagination.builder()
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalPage(userPage.getTotalPages())
                .currentElements(userPage.getNumberOfElements())
                .totalElements(userPage.getTotalElements())
                .build();

        return AdminUserListResponse.builder()
                .userList(userList)
                .pagination(pagination)
                .build();
    }

    // ----------------------게시글 관리 ---------------------------------
    // ------------------------------------------------------

    // 단순히 '처리하기' 버튼을 누름으로써, '처리중' 상태로 변환
    @Transactional
    public void viewReport(Long reportId) {
        adminRepository.findByReportIdAndStatus(reportId, ReportStatus.PENDING)
                .ifPresent(ReportEntity::startReportProcess);
    }

    // 게시글 삭제 처리(소프트 삭제)
    @Transactional
    public void processReport(PostReportProcessRequest req, Long reportId) {
        ReportEntity reportEntity = adminRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_REPORT));

        if(reportEntity.getStatus().equals(ReportStatus.DONE)) {
            throw new BusinessException(ErrorCode.ALREADY_REPORT_DONE);
        }

        // 게시글 아이디가 안 들어온 경우
        if (req.getPostId() == null) {
            throw new BusinessException(ErrorCode.NULL_POST_ID);
        }

        // 처리 순서 검증(PENDING -> IN_PROGRESS -> DONE)
        if (reportEntity.getStatus() != ReportStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.BAD_REPORT_STATUS);
        }

        if (!Objects.equals(req.getPostId(), reportEntity.getPost().getPostId())) {
            throw new BusinessException(ErrorCode.BAD_POST);
        }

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

        NotificationCreatedEvent event = NotificationCreatedEvent.builder()
                .receiverId(reportEntity.getReporter().getUserId())
                .targetId(req.getPostId())
                .type(NotificationType.REPORT)
                .build();

        publisher.publishEvent(event);
    }

    // 신고된 게시글 목록 페이지단위 조회
    public PostReportListResponse getPostReportSummary(ReportStatus status, Pageable pageable) {
        // 신고된 게시글 상태별 전체 조회. null/신고접수/처리중/처리완료
        Page<ReportEntity> reportPageEntity =
                (status == null) ? adminRepository.findAllBy(pageable)
                        : adminRepository.findAllByStatus(status, pageable);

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
