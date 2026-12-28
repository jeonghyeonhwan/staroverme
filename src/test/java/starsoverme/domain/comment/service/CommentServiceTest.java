package starsoverme.domain.comment.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.comment.converter.CommentConverter;
import starsoverme.domain.comment.dto.CommentCreateRequest;
import starsoverme.domain.comment.repository.CommentRepository;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    CommentRepository commentRepository;
    @Mock
    PostRepository postRepository;
    @Mock
    AuthRepository authRepository;
    @Mock
    CommentConverter commentConverter;
    @Mock
    ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    CommentService commentService;

    @Test
    @DisplayName("댓글 작성 : 비회원이면 LOGIN_REQUIRED 예외, 저장과 알림 발행을 하지 않는다")
    void createComment_guest() {
        // when & then
        assertThatThrownBy(() -> commentService.createComment(1L, null, new CommentCreateRequest("멋져요")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LOGIN_REQUIRED);
        verifyNoInteractions(commentRepository, applicationEventPublisher);
    }
}
