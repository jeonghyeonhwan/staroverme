package starsoverme.domain.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@Getter
@ToString
public class AuthRegisterResponse {
    Long userId;
    String email;
    String nickname;

    @Builder
    private AuthRegisterResponse(
            Long userId,
            String email,
            String nickname) {
        this.userId = userId;
        this.email = email;
        this.nickname = nickname;
    }
}
