package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PostSummaryResponse {
    private Long postId;
    private String title;
    private String writerNickname;
    private String thumbnailUrl;
    private String shootingLocationAddress;
    private int likeCount;
    private int viewCount;
    private LocalDateTime createdAt;
}