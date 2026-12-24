package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 회원 탈퇴
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserWithdrawRequest {
    @NotBlank(message = "비밀번호를 입력해주세요.")
    private String password;
}
