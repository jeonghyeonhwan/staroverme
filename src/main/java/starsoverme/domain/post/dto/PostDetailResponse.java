package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;
import starsoverme.domain.post.entity.PostVisibility;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class PostDetailResponse {
    private Long postId;
    private Long writerId;
    private String writerNickname;
    // 작성자가 탈퇴한 회원인지
    private boolean writerWithdrawn;
    // 로그인 사용자가 작성자를 팔로우 중인지
    private boolean following;
    private String title;
    private String content;
    private PostVisibility visibility;
    private String shootingLocationAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime shootingDate;
    private int viewCount;
    private int likeCount;
    private LocalDateTime createdAt;
    private List<PostPhotoResponse> photoList;
    private List<String> hashtagList;
    // 로그인 사용자가 작성자인지
    private boolean owner;
    // 좋아요 누른 여부
    private boolean liked;
    // 촬영 설정값 잠금 여부
    private boolean shootingSettingLocked;
    // 잠금이면 null
    private ShootingSettingResponse shootingSetting;
}