package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

// 마이페이지 내 정보
@Getter
@Builder
public class UserProfileResponse {
    private Long userId;
    private String email;
    private String nickname;
    private String role;
    private String profileImageUrl;     // 등록한 사진이 없으면 null
    private boolean activityAlarm;
    private boolean subscriptionAlarm;
    private boolean spotAlarm;
    private long postCount;
    private long commentCount;
    private long likeCount;
    private long followerCount;
    private long followingCount;
}
