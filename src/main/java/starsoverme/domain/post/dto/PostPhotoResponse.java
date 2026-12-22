package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

// 게시글 사진 응답
@Getter
@Builder
public class PostPhotoResponse {
    private Long photoId;
    private String photoUrl;
    private boolean representative;
}