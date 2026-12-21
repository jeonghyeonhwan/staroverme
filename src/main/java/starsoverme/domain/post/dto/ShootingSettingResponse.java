package starsoverme.domain.post.dto;

import lombok.Builder;
import lombok.Getter;

// 촬영값 설정
@Getter
@Builder
public class ShootingSettingResponse {
    private String camera;
    private String lens;
    private Integer iso;
    private String aperture;
    private String shutterSpeed;
    private String focalLength;
}