package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

// 다른 회원 프로필
@Getter
@Builder
public class UserPublicProfileResponse {
    private String nickname;
    private String profileImageUrl;     // 등록한 사진이 없으면 null
    private long postCount;
    private long commentCount;
    private long followerCount;
    private long followingCount;
    private boolean mine;               // 본인 프로필인지
    private boolean following;          // 내가 팔로우 중인지
    private boolean withdrawn;          // 탈퇴한 회원인지
}
