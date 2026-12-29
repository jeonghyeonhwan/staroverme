package starsoverme.domain.notification.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.admin.dto.ReportResult;
import starsoverme.domain.astro.service.AstroEventService;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.converter.NotificationConverter;
import starsoverme.domain.notification.dto.NotificationResponse;
import starsoverme.domain.notification.entity.Notification;
import starsoverme.domain.notification.repository.NotificationRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.report.entity.ReportEntity;
import starsoverme.domain.report.repository.ReportRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final Long RECEIVER_ID = 1L;
    private static final Long SENDER_ID = 2L;
    private static final Long NOTIFICATION_ID = 10L;

    @Mock
    ApplicationEventPublisher publisher;
    @Mock
    NotificationRepository notificationRepository;
    @Mock
    AuthService authService;
    @Mock
    AstroEventService astroEventService;
    @Mock
    ReportRepository reportRepository;
    @Spy
    NotificationConverter notificationConverter;    // 의존성이 없어 진짜 객체로 문구까지 확인
    @InjectMocks
    NotificationService notificationService;

    // ===================== create =====================

    @Test
    @DisplayName("생성 : 알림을 저장하고 보낸 사람 닉네임이 담긴 응답을 발행한다")
    void create_success() {
        // given
        givenReceiver(true, true, true);
        given(authService.getNickname(SENDER_ID)).willReturn("회원2");

        // when
        notificationService.create(NotificationCreatedEvent.builder()
                .receiverId(RECEIVER_ID)
                .senderId(SENDER_ID)
                .targetId(5L)
                .type(NotificationType.LIKE)
                .build());

        // then
        Notification saved = savedNotification();
        assertThat(saved.getReceiverId()).isEqualTo(RECEIVER_ID);
        assertThat(saved.getSenderId()).isEqualTo(SENDER_ID);
        assertThat(saved.getTargetId()).isEqualTo(5L);
        assertThat(saved.getType()).isEqualTo(NotificationType.LIKE);
        assertThat(saved.isRead()).isFalse();

        NotificationResponse response = publishedResponse();
        assertThat(response.getReceiverId()).isEqualTo(RECEIVER_ID);
        assertThat(response.getMessage()).isEqualTo("회원2님이 회원님의 글을 좋아합니다.");
    }

    @Test
    @DisplayName("생성 : 시스템 알림은 보낸 사람 없이 저장하고 닉네임을 조회하지 않는다")
    void create_systemNotification() {
        // given
        givenReceiver(true, true, true);

        // when
        notificationService.create(eventOf(NotificationType.SUBSCRIPTION));

        // then
        assertThat(savedNotification().getSenderId()).isNull();
        assertThat(publishedResponse().getMessage()).isEqualTo("구독 상태가 변경되었습니다.");
        verify(authService, never()).getNickname(any());
    }

    @Test
    @DisplayName("생성 : 천문현상 알림은 날짜와 현상명이 담긴 문구로 발행한다")
    void create_astroAlarm() {
        // given
        givenReceiver(true, true, true);
        given(astroEventService.getAlarmLabelMap(List.of(6L))).willReturn(Map.of(6L, "(1월 4일) 사분의자리 유성우 극대"));

        // when
        notificationService.create(NotificationCreatedEvent.builder()
                .receiverId(RECEIVER_ID)
                .targetId(6L)
                .type(NotificationType.ASTRO_WEEK_BEFORE)
                .build());

        // then
        assertThat(publishedResponse().getMessage())
                .isEqualTo("7일 뒤(1월 4일) 사분의자리 유성우 극대 현상이 있습니다.");
    }

    @Test
    @DisplayName("생성 : 신고 처리 알림은 관리자가 작성한 안내 메시지로 발행한다")
    void create_report() {
        // given : % 가 들어가도 그대로 표시되는지 함께 확인
        givenReceiver(true, true, true);
        ReportEntity report = reportOf(5L, "100% 확인 후 삭제했습니다.");
        given(reportRepository.findByReporter_UserIdAndPost_PostIdIn(RECEIVER_ID, List.of(5L)))
                .willReturn(List.of(report));

        // when
        notificationService.create(NotificationCreatedEvent.builder()
                .receiverId(RECEIVER_ID)
                .targetId(5L)
                .type(NotificationType.REPORT)
                .build());

        // then
        assertThat(publishedResponse().getMessage()).isEqualTo("[server] 신고된 게시글이 삭제되었습니다.\n처리 상세내용 : 100% 확인 후 삭제했습니다.");
    }

    // 해당 설정 하나만 끄고 나머지는 켜서, 타입이 올바른 설정을 보는지 확인
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "COMMENT,      false, true,  true",
            "LIKE,         false, true,  true",
            "FOLLOW,       false, true,  true",
            "SUBSCRIPTION, true,  false, true",
            "SUBSCRIPTION_START, true,  false, true",
            "SUBSCRIPTION_CANCELED, true,  false, true",
            "SUBSCRIPTION_RENEW_SOON, true,  false, true",
            "SUBSCRIPTION_EXPIRE_SOON, true,  false, true",
            "SUBSCRIPTION_EXPIRED, true,  false, true",
            "SPOT,         true,  true,  false",
            "ASTRO,        true,  true,  false",
            "ASTRO_WEEK_BEFORE, true,  true,  false",
            "ASTRO_DAY_BEFORE, true,  true,  false"
    })
    @DisplayName("생성 : 해당 알림 수신을 끄면 저장하지도 발행하지도 않는다")
    void create_alarmOff(
            NotificationType type,
            boolean activity,
            boolean subscription,
            boolean spot
    ) {
        // given
        givenReceiver(activity, subscription, spot);

        // when
        notificationService.create(eventOf(type));

        // then
        verifyNoInteractions(notificationRepository, publisher);
    }

    // 해당 설정 하나만 켜고 나머지는 꺼서, 다른 설정의 영향을 받지 않는지 확인
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "COMMENT,      true,  false, false",
            "LIKE,         true,  false, false",
            "FOLLOW,       true,  false, false",
            "SUBSCRIPTION, false, true,  false",
            "SUBSCRIPTION_START, false, true,  false",
            "SUBSCRIPTION_CANCELED, false, true,  false",
            "SUBSCRIPTION_RENEW_SOON, false, true,  false",
            "SUBSCRIPTION_EXPIRE_SOON, false, true,  false",
            "SUBSCRIPTION_EXPIRED, false, true,  false",
            "SPOT,         false, false, true",
            "ASTRO,        false, false, true",
            "ASTRO_WEEK_BEFORE, false, false, true",
            "ASTRO_DAY_BEFORE, false, false, true",
            "REPORT,       false, false, false"     // 설정이 없어 모두 꺼도 전송
    })
    @DisplayName("생성 : 다른 알림 수신을 꺼도 해당 설정이 켜져 있으면 전송한다")
    void create_onlyRelatedAlarmOn(
            NotificationType type,
            boolean activity,
            boolean subscription,
            boolean spot
    ) {
        // given
        givenReceiver(activity, subscription, spot);

        // when
        notificationService.create(eventOf(type));

        // then
        assertThat(savedNotification().getType()).isEqualTo(type);
        assertThat(publishedResponse().getType()).isEqualTo(type);
    }

    @Test
    @DisplayName("생성 : 받는 사람이 없으면 NOT_FOUND_USER 예외")
    void create_receiverNotFound() {
        // given
        given(authService.findById(RECEIVER_ID)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationService.create(eventOf(NotificationType.REPORT)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND_USER);
        verifyNoInteractions(notificationRepository, publisher);
    }

    // ===================== getNotifications =====================

    @Test
    @DisplayName("목록 : 시스템 알림은 고정 문구, 찾을 수 없는 회원은 '알 수 없음'으로 표시한다")
    void getNotifications_messages() {
        // given
        given(notificationRepository.findByReceiverIdOrderByNotificationIdDesc(RECEIVER_ID))
                .willReturn(List.of(
                        notificationOf(SENDER_ID, NotificationType.FOLLOW),
                        notificationOf(999L, NotificationType.COMMENT),
                        notificationOf(null, NotificationType.REPORT)));
        given(authService.getNicknameMap(List.of(SENDER_ID, 999L)))
                .willReturn(Map.of(SENDER_ID, "회원2"));

        // when
        List<NotificationResponse> result = notificationService.getNotifications(RECEIVER_ID);

        // then
        assertThat(result).extracting(NotificationResponse::getMessage)
                .containsExactly(
                        "회원2님이 회원님을 팔로우합니다.",
                        "알 수 없음님이 댓글을 남겼습니다.",
                        "[server] 신고된 게시글이 삭제되었습니다.");
    }

    @Test
    @DisplayName("목록 : 천문현상 알림은 날짜와 현상명을 표시하고, 삭제된 현상이면 이름 없이 표시한다")
    void getNotifications_astroAlarm() {
        // given
        given(notificationRepository.findByReceiverIdOrderByNotificationIdDesc(RECEIVER_ID))
                .willReturn(List.of(astroNotificationOf(6L), astroNotificationOf(999L)));
        given(astroEventService.getAlarmLabelMap(List.of(6L, 999L)))
                .willReturn(Map.of(6L, "(1월 4일) 사분의자리 유성우 극대"));

        // when
        List<NotificationResponse> result = notificationService.getNotifications(RECEIVER_ID);

        // then
        assertThat(result).extracting(NotificationResponse::getMessage)
                .containsExactly(
                        "내일(1월 4일) 사분의자리 유성우 극대 현상이 있습니다.",
                        "내일 천문 현상이 있습니다.");
    }

    @Test
    @DisplayName("목록 : 신고 처리 알림은 게시글별 안내 메시지를 표시하고, 메시지가 비어 있으면 상세내용 없이 표시한다")
    void getNotifications_report() {
        // given
        given(notificationRepository.findByReceiverIdOrderByNotificationIdDesc(RECEIVER_ID))
                .willReturn(List.of(reportNotificationOf(5L), reportNotificationOf(6L)));
        ReportEntity report = reportOf(5L, "삭제 조치했습니다.");
        ReportEntity blankReport = ReportEntity.builder().build();
        blankReport.completeReportProcess(" ", ReportResult.DELETE);
        given(reportRepository.findByReporter_UserIdAndPost_PostIdIn(RECEIVER_ID, List.of(5L, 6L)))
                .willReturn(List.of(report, blankReport));

        // when
        List<NotificationResponse> result = notificationService.getNotifications(RECEIVER_ID);

        // then
        assertThat(result).extracting(NotificationResponse::getMessage)
                .containsExactly(
                        "[server] 신고된 게시글이 삭제되었습니다.\n처리 상세내용 : 삭제 조치했습니다.",
                        "[server] 신고된 게시글이 삭제되었습니다.");
    }

    @Test
    @DisplayName("목록 : 시스템 알림만 있어도 예외 없이 조회한다")
    void getNotifications_onlySystem() {
        // given : 보낸 사람이 없으면 실제 서비스도 Map.of() 를 반환 (null 로 조회하면 NPE)
        given(notificationRepository.findByReceiverIdOrderByNotificationIdDesc(RECEIVER_ID))
                .willReturn(List.of(notificationOf(null, NotificationType.SPOT)));
        given(authService.getNicknameMap(List.of())).willReturn(Map.of());

        // when
        List<NotificationResponse> result = notificationService.getNotifications(RECEIVER_ID);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSenderId()).isNull();
    }

    // ===================== read =====================

    @Test
    @DisplayName("읽음 : 본인 알림이면 읽음으로 바뀐다")
    void read_success() {
        // given
        Notification notification = notificationOf(SENDER_ID, NotificationType.LIKE);
        given(notificationRepository.findById(NOTIFICATION_ID)).willReturn(Optional.of(notification));

        // when
        notificationService.read(RECEIVER_ID, NOTIFICATION_ID);

        // then
        assertThat(notification.isRead()).isTrue();
    }

    @Test
    @DisplayName("읽음 : 다른 사람의 알림이면 NOT_FOUND_NOTIFICATION 예외, 읽음으로 바뀌지 않는다")
    void read_notOwner() {
        // given
        Notification notification = notificationOf(SENDER_ID, NotificationType.LIKE);
        given(notificationRepository.findById(NOTIFICATION_ID)).willReturn(Optional.of(notification));

        // when & then
        assertThatThrownBy(() -> notificationService.read(999L, NOTIFICATION_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND_NOTIFICATION);
        assertThat(notification.isRead()).isFalse();
    }

    @Test
    @DisplayName("전체 읽음 : 로그인한 회원의 알림만 한 번에 읽음 처리한다")
    void readAll() {
        // when
        notificationService.readAll(RECEIVER_ID);

        // then
        verify(notificationRepository).readAll(RECEIVER_ID);
    }

    @Test
    @DisplayName("삭제 : 본인의 알림이면 삭제한다")
    void delete() {
        // given
        Notification notification = notificationOf(SENDER_ID, NotificationType.LIKE);
        given(notificationRepository.findById(NOTIFICATION_ID)).willReturn(Optional.of(notification));

        // when
        notificationService.delete(RECEIVER_ID, NOTIFICATION_ID);

        // then
        verify(notificationRepository).delete(notification);
    }

    @Test
    @DisplayName("삭제 : 다른 사람의 알림이면 NOT_FOUND_NOTIFICATION 예외, 삭제하지 않는다")
    void delete_notOwner() {
        // given
        Notification notification = notificationOf(SENDER_ID, NotificationType.LIKE);
        given(notificationRepository.findById(NOTIFICATION_ID)).willReturn(Optional.of(notification));

        // when & then
        assertThatThrownBy(() -> notificationService.delete(999L, NOTIFICATION_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND_NOTIFICATION);
        verify(notificationRepository, never()).delete(any());
    }

    @Test
    @DisplayName("전체 삭제 : 로그인한 회원의 알림만 삭제한다")
    void deleteAll() {
        // when
        notificationService.deleteAll(RECEIVER_ID);

        // then
        verify(notificationRepository).deleteAllByReceiverId(RECEIVER_ID);
    }

    // ===================== 공통 준비 메서드 =====================

    private void givenReceiver(
            boolean activity,
            boolean subscription,
            boolean spot
    ) {
        AuthEntity receiver = AuthEntity.builder().nickname("회원1").build();
        receiver.changeAlarms(activity, subscription, spot);
        given(authService.findById(RECEIVER_ID)).willReturn(Optional.of(receiver));
    }

    private NotificationCreatedEvent eventOf(NotificationType type) {
        return NotificationCreatedEvent.builder()
                .receiverId(RECEIVER_ID)
                .type(type)
                .build();
    }

    private Notification notificationOf(Long senderId, NotificationType type) {
        return Notification.builder()
                .receiverId(RECEIVER_ID)
                .senderId(senderId)
                .type(type)
                .build();
    }

    private Notification astroNotificationOf(Long eventId) {
        return Notification.builder()
                .receiverId(RECEIVER_ID)
                .targetId(eventId)
                .type(NotificationType.ASTRO_DAY_BEFORE)
                .build();
    }

    private Notification reportNotificationOf(Long postId) {
        return Notification.builder()
                .receiverId(RECEIVER_ID)
                .targetId(postId)
                .type(NotificationType.REPORT)
                .build();
    }

    private ReportEntity reportOf(Long postId, String message) {
        PostEntity post = mock(PostEntity.class);
        given(post.getPostId()).willReturn(postId);
        ReportEntity report = ReportEntity.builder().post(post).build();
        report.completeReportProcess(message, ReportResult.DELETE);
        return report;
    }

    private Notification savedNotification() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        return captor.getValue();
    }

    private NotificationResponse publishedResponse() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        return (NotificationResponse) captor.getValue();
    }
}
