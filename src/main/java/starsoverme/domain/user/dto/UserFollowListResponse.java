package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

import java.util.List;

// 팔로워 · 팔로잉 목록
@Getter
@Builder
public class UserFollowListResponse {
    private List<UserFollowSummaryResponse> userList;
    private int page;
    private boolean hasNext;
}
