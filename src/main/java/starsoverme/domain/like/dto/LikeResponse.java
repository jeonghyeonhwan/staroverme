package starsoverme.domain.like.dto;

import lombok.Builder;
import lombok.Getter;

// 좋아요
@Getter
@Builder
public class LikeResponse {
    private Long postId;
    private boolean liked;
    private int likeCount;
}