package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-20

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@Getter
@ToString
public class AuthRegisterResponse {
    private Long userId;
    private String email;
    private String nickname;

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
