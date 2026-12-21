package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

// 게시글 목록
@Getter
@Builder
public class PostListResponse {
    private List<PostSummaryResponse> postList;
    private int page;
    private boolean hasNext;
}