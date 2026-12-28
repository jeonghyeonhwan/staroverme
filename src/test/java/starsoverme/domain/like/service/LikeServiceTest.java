package starsoverme.domain.like.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.like.repository.LikeRepository;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.service.PostService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {

    private static final Long POST_ID = 5L;
    private static final Long LOGIN_USER_ID = 3L;
    private static final Long WRITER_ID = 9L;

    @Mock
    LikeRepository likeRepository;
    @Mock
    AuthRepository authRepository;
    @Mock
    PostService postService;
    @Mock
    ApplicationEventPublisher publisher;
    @InjectMocks
    LikeService likeService;

    @Test
    @DisplayName("좋아요 : 좋아요 수를 늘리고 게시글 작성자에게 알림을 발행한다")
    void likePost() {
        // given
        AuthEntity writer = mock(AuthEntity.class);
        given(writer.getUserId()).willReturn(WRITER_ID);
        PostEntity post = PostEntity.builder().user(writer).build();
        given(postService.getViewablePost(POST_ID, LOGIN_USER_ID)).willReturn(post);

        // when
        likeService.likePost(POST_ID, LOGIN_USER_ID);

        // then
        assertThat(post.getLikeCount()).isEqualTo(1);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publishEvent(captor.capture());
        NotificationCreatedEvent event = (NotificationCreatedEvent) captor.getValue();
        assertThat(event.getReceiverId()).isEqualTo(WRITER_ID);
        assertThat(event.getSenderId()).isEqualTo(LOGIN_USER_ID);
        assertThat(event.getTargetId()).isEqualTo(POST_ID);
        assertThat(event.getType()).isEqualTo(NotificationType.LIKE);
    }
}
