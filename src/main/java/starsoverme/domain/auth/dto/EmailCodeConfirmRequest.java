package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-28

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 인증 코드 확인 요청
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class EmailCodeConfirmRequest {
    @NotBlank(message = "이메일을 입력해주세요.")
    private String email;

    @NotBlank(message = "인증 코드를 입력해주세요.")
    @Pattern(regexp = "^\\d{6}$", message = "인증 코드는 숫자 6자리입니다.")
    private String code;
}
