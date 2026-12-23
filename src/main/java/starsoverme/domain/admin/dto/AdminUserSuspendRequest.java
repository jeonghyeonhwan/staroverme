package starsoverme.domain.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdminUserSuspendRequest {
    @NotBlank(message = "정지 사유를 입력하지 않았습니다.")
    @Size(max = 300, message = "정지 사유를 300자 이하로 입력하세요.")
    private String suspendReason;
}
