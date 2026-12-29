package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;

// 비밀번호 변경 (새 비밀번호 규칙은 회원가입과 동일)
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserPasswordUpdateRequest {
    @NotBlank(message = "현재 비밀번호를 입력해주세요.")
    private String currentPassword;

    @NotBlank(message = "새 비밀번호를 입력해주세요.")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "비밀번호는 영문과 숫자를 포함해 8자 이상이어야 합니다."
    )
    private String newPassword;

    // 한글은 한 글자가 3바이트라서 72자 이하여도 72바이트를 넘을 수 있음
    @JsonIgnore
    @AssertTrue(message = "비밀번호가 너무 깁니다. 한글은 영문보다 길게 계산됩니다.")
    public boolean isNewPasswordWithinByteLimit() {
        // 72자를 넘는 경우는 위의 @Pattern 이 거절
        return newPassword == null || newPassword.length() > 72
                || newPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
