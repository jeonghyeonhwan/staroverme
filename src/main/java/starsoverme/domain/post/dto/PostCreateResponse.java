package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

// 게시글 작성 결과 (작성 후 상세 화면 이동용)
@Getter
@Builder
public class PostCreateResponse {
    private Long postId;
}