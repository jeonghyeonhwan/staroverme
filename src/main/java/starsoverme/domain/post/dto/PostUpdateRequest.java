package starsoverme.domain.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import starsoverme.domain.post.entity.PostVisibility;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// 게시글 수정
@Getter
@NoArgsConstructor
public class PostUpdateRequest {
    @NotBlank(message = "제목을 입력해 주세요.")
    @Size(max = 100, message = "제목은 100자 이하로 입력해 주세요.")
    private String title;

    @NotBlank(message = "설명을 입력해 주세요.")
    private String content;

    @NotNull(message = "공개 범위를 선택해 주세요.")
    private PostVisibility visibility;

    @NotBlank(message = "촬영 장소를 입력해 주세요.")
    private String shootingLocationAddress;

    private BigDecimal latitude;
    private BigDecimal longitude;

    @NotNull(message = "촬영 일시를 입력해 주세요.")
    private LocalDateTime shootingDate;

    private List<String> hashtagList;

    private List<Long> deletePhotoIdList;

    // 촬영 설정값
    private String camera;
    private String lens;
    @Positive(message = "ISO는 0보다 큰 숫자로 입력해 주세요.")
    private Integer iso;
    private String aperture;
    private String shutterSpeed;
    private String focalLength;

    public boolean isShootingSettingEmpty() {
        return camera == null
                && lens == null
                && iso == null
                && aperture == null
                && shutterSpeed == null
                && focalLength == null;
    }
}