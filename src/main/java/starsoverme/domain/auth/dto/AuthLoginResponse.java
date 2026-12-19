package starsoverme.domain.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AuthLoginResponse {
    private Long userId;
    private String email;
    private String nickname;
    private Role role;
    private String status;

}
