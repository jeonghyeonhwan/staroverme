package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.nio.charset.StandardCharsets;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString(exclude = "password")
public class AuthRegisterRequest {
    @NotBlank(message = "이메일을 입력해주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 100, message = "이메일은 100자 이하로 입력해주세요.")
    private String email;

    // 8자 이상, 영문과 숫자를 각각 1개 이상 포함
    // 이유: BCrypt 는 72바이트까지만 처리
    @NotBlank(message = "비밀번호를 입력해주세요.")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "비밀번호는 영문과 숫자를 포함해 8자 이상이어야 합니다."
    )
    private String password;

    @NotBlank(message = "닉네임을 입력해주세요.")
    @Size(min = 2, max = 12, message = "닉네임은 2~12자로 입력해주세요.")
    private String nickname;

    // 한글은 한 글자가 3바이트라서 72자 이하여도 72바이트를 넘을 수 있음
    @JsonIgnore
    @AssertTrue(message = "비밀번호가 너무 깁니다. 한글은 영문보다 길게 계산됩니다.")
    public boolean isPasswordWithinByteLimit() {
        // 72자를 넘는 경우는 위의 @Pattern 이 거절
        return password == null || password.length() > 72
                || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
