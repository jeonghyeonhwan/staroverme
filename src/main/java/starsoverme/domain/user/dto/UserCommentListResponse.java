package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

import java.util.List;

// 마이페이지 내 댓글 목록
@Getter
@Builder
public class UserCommentListResponse {
    private List<UserCommentSummaryResponse> commentList;
    private int page;
    private boolean hasNext;
}
