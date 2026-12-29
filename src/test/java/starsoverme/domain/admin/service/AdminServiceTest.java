package starsoverme.domain.admin.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.admin.dto.PostReportProcessRequest;
import starsoverme.domain.admin.dto.ReportResult;
import starsoverme.domain.admin.repository.AdminRepository;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.entity.ReportStatus;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

// 신고 처리와 알림 발행 검증
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    private static final Long REPORT_ID = 100L;
    private static final Long POST_ID = 10L;
    private static final Long REPORTER_ID = 3L;

    @Mock
    AdminRepository adminRepository;
    @Mock
    PostRepository postRepository;
    @Mock
    AuthRepository authRepository;
    @Mock
    ApplicationEventPublisher publisher;
    @InjectMocks
    AdminService adminService;

    @Test
    @DisplayName("신고 처리 : DELETE 면 게시글을 삭제하고 신고자에게 알림을 발행한다")
    void processReport_delete() {
        // given
        AuthEntity reporter = mock(AuthEntity.class);
        given(reporter.getUserId()).willReturn(REPORTER_ID);
        PostEntity post = postOf(POST_ID);
        ReportEntity report = givenReport(post, reporter);
        report.startReportProcess();
        given(postRepository.findById(POST_ID)).willReturn(Optional.of(post));

        // when
        adminService.processReport(requestOf(ReportResult.DELETE), REPORT_ID);

        // then
        assertThat(post.getStatus()).isEqualTo(PostStatus.ADMIN_DELETED);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.DONE);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        NotificationCreatedEvent event = (NotificationCreatedEvent) captor.getValue();
        assertThat(event.getReceiverId()).isEqualTo(REPORTER_ID);
        assertThat(event.getSenderId()).isNull();
        assertThat(event.getTargetId()).isEqualTo(POST_ID);
        assertThat(event.getType()).isEqualTo(NotificationType.REPORT);
    }

    @Test
    @DisplayName("신고 처리 : KEEP 이면 처리 완료만 하고 게시글 삭제와 알림 발행은 하지 않는다")
    void processReport_keep() {
        // given
        PostEntity post = postOf(POST_ID);
        ReportEntity report = givenReport(post, mock(AuthEntity.class));
        report.startReportProcess();

        // when
        adminService.processReport(requestOf(ReportResult.KEEP), REPORT_ID);

        // then
        assertThat(report.getStatus()).isEqualTo(ReportStatus.DONE);
        assertThat(post.getStatus()).isEqualTo(PostStatus.NORMAL);
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("신고 처리 : 이미 처리된 신고면 ALREADY_REPORT_DONE 예외, 알림을 발행하지 않는다")
    void processReport_alreadyDone() {
        // given
        ReportEntity report = givenReport(PostEntity.builder().build(), mock(AuthEntity.class));
        report.completeReportProcess("안내 메시지", ReportResult.KEEP);

        // when & then
        assertThatThrownBy(() -> adminService.processReport(mock(PostReportProcessRequest.class), REPORT_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ALREADY_REPORT_DONE);
        verifyNoInteractions(postRepository, publisher);
    }

    private PostEntity postOf(Long postId) {
        PostEntity post = PostEntity.builder().build();
        ReflectionTestUtils.setField(post, "postId", postId);
        return post;
    }

    private ReportEntity givenReport(PostEntity post, AuthEntity reporter) {
        ReportEntity report = ReportEntity.builder()
                .post(post)
                .reporter(reporter)
                .reason("신고 사유")
                .build();
        given(adminRepository.findById(REPORT_ID)).willReturn(Optional.of(report));
        return report;
    }

    // 요청 DTO 에 생성자나 setter 가 없어 Mock 으로 값을 정함
    private PostReportProcessRequest requestOf(ReportResult result) {
        PostReportProcessRequest request = mock(PostReportProcessRequest.class);
        given(request.getPostId()).willReturn(POST_ID);
        given(request.getResult()).willReturn(result);
        given(request.getMessage()).willReturn("안내 메시지");
        return request;
    }
}
