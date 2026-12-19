package starsoverme.domain.auth.dto;

import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AuthLoginRequest {
    private Long userId;
    private String email;
    private String nickname;
    private Role role;
    private String status;

}
