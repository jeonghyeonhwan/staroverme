package starsoverme.domain.like.converter;

import starsoverme.domain.like.dto.LikeResponse;
import starsoverme.domain.post.entity.PostEntity;

public final class LikeConverter {
    private LikeConverter() {
    }

    // [Entity] 게시글 + 좋아요 -> [DTO] 좋아요
    public static LikeResponse toLikeResponse(PostEntity post, boolean liked) {
        return LikeResponse.builder()
                .postId(post.getPostId())
                .liked(liked)
                .likeCount(post.getLikeCount())
                .build();
    }
}