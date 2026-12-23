package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

// 마이페이지 게시글 카드 1개
@Getter
@Builder
public class UserPostSummaryResponse {
    private Long postId;
    private String title;
    private String thumbnailUrl;
    private int likeCount;
    private long commentCount;
}
