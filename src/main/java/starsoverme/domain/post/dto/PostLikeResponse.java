package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

// 좋아요
@Getter
@Builder
public class PostLikeResponse {
    private Long postId;
    private boolean liked;
    private int likeCount;
}