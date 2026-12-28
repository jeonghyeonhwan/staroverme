package starsoverme.domain.follow.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.follow.converter.FollowConverter;
import starsoverme.domain.follow.entity.FollowEntity;
import starsoverme.domain.follow.repository.FollowRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class FollowServiceTest {

    private static final Long FROM_USER_ID = 1L;
    private static final Long TO_USER_ID = 2L;

    @Mock
    ApplicationEventPublisher publisher;
    @Mock
    FollowRepository followRepository;
    @Mock
    AuthService authService;

    FollowService followService;

    @BeforeEach
    void setUp() {
        followService = new FollowService(
                publisher, followRepository, new FollowConverter(authService), authService);
    }

    @Test
    @DisplayName("팔로우 : 저장하고 상대 회원에게 알림을 발행한다")
    void createFollow() {
        // given
        given(authService.findById(TO_USER_ID)).willReturn(Optional.of(AuthEntity.builder().build()));

        // when
        followService.createFollow(FROM_USER_ID, TO_USER_ID);

        // then
        ArgumentCaptor<FollowEntity> follow = ArgumentCaptor.forClass(FollowEntity.class);
        verify(followRepository).save(follow.capture());
        assertThat(follow.getValue().getFromUserId()).isEqualTo(FROM_USER_ID);
        assertThat(follow.getValue().getToUserId()).isEqualTo(TO_USER_ID);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        NotificationCreatedEvent event = (NotificationCreatedEvent) captor.getValue();
        assertThat(event.getReceiverId()).isEqualTo(TO_USER_ID);
        assertThat(event.getSenderId()).isEqualTo(FROM_USER_ID);
        assertThat(event.getType()).isEqualTo(NotificationType.FOLLOW);
    }

    @Test
    @DisplayName("팔로우 : 탈퇴한 회원이면 WITHDRAWN 예외, 저장과 알림 발행을 하지 않는다")
    void createFollow_withdrawn() {
        // given
        AuthEntity withdrawn = AuthEntity.builder().email("star@test.com").nickname("별지기").build();
        withdrawn.withdraw();
        given(authService.findById(TO_USER_ID)).willReturn(Optional.of(withdrawn));

        // when & then
        assertThatThrownBy(() -> followService.createFollow(FROM_USER_ID, TO_USER_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.WITHDRAWN);
        verify(followRepository, never()).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("팔로우 취소 : 팔로우 기록을 삭제한다")
    void deleteFollow() {
        // given
        FollowEntity follow = FollowEntity.builder().fromUserId(FROM_USER_ID).toUserId(TO_USER_ID).build();
        given(followRepository.findByFromUserIdAndToUserId(FROM_USER_ID, TO_USER_ID))
                .willReturn(Optional.of(follow));

        // when
        followService.deleteFollow(FROM_USER_ID, TO_USER_ID);

        // then
        verify(followRepository).delete(follow);
    }

    @Test
    @DisplayName("팔로우 : 비회원이면 LOGIN_REQUIRED 예외, 저장과 알림 발행을 하지 않는다")
    void createFollow_guest() {
        // when & then
        assertThatThrownBy(() -> followService.createFollow(null, TO_USER_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LOGIN_REQUIRED);
        verifyNoInteractions(followRepository, publisher);
    }

    @Test
    @DisplayName("팔로우 취소 : 비회원이면 LOGIN_REQUIRED 예외, 삭제하지 않는다")
    void deleteFollow_guest() {
        // when & then
        assertThatThrownBy(() -> followService.deleteFollow(null, TO_USER_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LOGIN_REQUIRED);
        verifyNoInteractions(followRepository);
    }
}
