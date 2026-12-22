package starsoverme.domain.comment.converter;

import org.springframework.stereotype.Component;
import starsoverme.domain.comment.dto.CommentResponse;
import starsoverme.domain.comment.entity.CommentEntity;

@Component
public class CommentConverter {

    public CommentResponse toCommentResponse(
            CommentEntity comment,
            String nickname
    ) {
        return CommentResponse.builder()
                .commentId(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .nickname(nickname)
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}