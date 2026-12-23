package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

// 팔로워 · 팔로잉 목록의 회원 1명
@Getter
@Builder
public class UserFollowSummaryResponse {
    private Long userId;
    private String nickname;
    private String profileImageUrl;     // 등록한 사진이 없으면 null
    private long postCount;
    private boolean mine;               // 본인인지
    private boolean following;          // 내가 팔로우 중인지
    private boolean withdrawn;          // 탈퇴한 회원인지
}
