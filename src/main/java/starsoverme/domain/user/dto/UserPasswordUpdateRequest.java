package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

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
}
