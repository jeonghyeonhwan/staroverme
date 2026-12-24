package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import lombok.Builder;
import lombok.Getter;

// 프로필 사진 변경 결과
@Getter
@Builder
public class UserPhotoResponse {
    private String profileImageUrl;
}
