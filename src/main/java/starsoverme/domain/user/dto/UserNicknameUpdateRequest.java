package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 닉네임 변경 (규칙은 회원가입과 동일)
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserNicknameUpdateRequest {
    @NotBlank(message = "닉네임을 입력해주세요.")
    @Size(min = 2, max = 12, message = "닉네임은 2~12자로 입력해주세요.")
    private String nickname;
}
