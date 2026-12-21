package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

// 게시글 작성
@Getter
@Builder
public class PostCreateResponse {
    private Long postId;
}