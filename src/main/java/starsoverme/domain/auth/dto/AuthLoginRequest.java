package starsoverme.domain.auth.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AuthLoginRequest {
    private Long userId;
    private String email;
    private String nickname;
    private String role;
    private String status;

}
