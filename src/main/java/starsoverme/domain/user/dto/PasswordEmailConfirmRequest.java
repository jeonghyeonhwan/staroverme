package starsoverme.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 비밀번호 변경 인증 코드 확인 요청
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class PasswordEmailConfirmRequest {
    @NotBlank(message = "인증 코드를 입력해주세요.")
    @Pattern(regexp = "^\\d{6}$", message = "인증 코드는 숫자 6자리입니다.")
    private String code;
}
