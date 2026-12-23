package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

// 마이페이지 내 댓글 1개
@Getter
@Builder
public class UserCommentSummaryResponse {
    private Long commentId;
    private Long postId;
    private String postTitle;
    private String content;
    private LocalDateTime createdAt;
}
