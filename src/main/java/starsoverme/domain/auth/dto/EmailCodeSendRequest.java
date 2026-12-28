package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-28

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 인증 코드 발송 요청
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class EmailCodeSendRequest {
    @NotBlank(message = "이메일을 입력해주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 100, message = "이메일은 100자 이하로 입력해주세요.")
    private String email;
}
