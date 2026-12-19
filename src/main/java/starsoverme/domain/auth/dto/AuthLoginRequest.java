package starsoverme.domain.auth.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AuthLoginRequest {
    private String email;
    private String password;

}
