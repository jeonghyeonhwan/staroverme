package starsoverme.domain.post.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
    @Size(max = 20000, message = "설명은 20,000자 이하로 입력해 주세요.")
    private String content;

    @NotNull(message = "공개 범위를 선택해 주세요.")
    private PostVisibility visibility;

    @NotBlank(message = "촬영 장소를 입력해 주세요.")
    @Size(max = 255, message = "촬영 장소는 255자 이하로 입력해 주세요.")
    private String shootingLocationAddress;

    @DecimalMin(value = "-90", message = "위도가 올바르지 않습니다.")
    @DecimalMax(value = "90", message = "위도가 올바르지 않습니다.")
    @NotNull(message = "장소를 검색해서 선택해 주세요.")
    private BigDecimal latitude;

    @DecimalMin(value = "-180", message = "경도가 올바르지 않습니다.")
    @DecimalMax(value = "180", message = "경도가 올바르지 않습니다.")
    @NotNull(message = "장소를 검색해서 선택해 주세요.")
    private BigDecimal longitude;

    @NotNull(message = "촬영 일시를 입력해 주세요.")
    private LocalDateTime shootingDate;

    private List<@Size(max = 50, message = "해시태그는 50자 이하로 입력해 주세요.") String> hashtagList;

    private List<Long> deletePhotoIdList;
    private Long representativePhotoId;

    // 촬영 설정값
    @Size(max = 100, message = "카메라는 100자 이하로 입력해 주세요.")
    private String camera;

    @Size(max = 100, message = "렌즈는 100자 이하로 입력해 주세요.")
    private String lens;

    @Positive(message = "ISO는 0보다 큰 숫자로 입력해 주세요.")
    private Integer iso;

    @Size(max = 20, message = "조리개는 20자 이하로 입력해 주세요.")
    private String aperture;

    @Size(max = 20, message = "노출 시간은 20자 이하로 입력해 주세요.")
    private String shutterSpeed;

    @Size(max = 20, message = "초점 거리는 20자 이하로 입력해 주세요.")
    private String focalLength;

    // 촬영 설정값 검증
    public boolean isShootingSettingEmpty() {
        return camera == null
                && lens == null
                && iso == null
                && aperture == null
                && shutterSpeed == null
                && focalLength == null;
    }
}