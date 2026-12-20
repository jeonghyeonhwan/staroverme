package starsoverme.domain.auth.dto;
// 작성자 : 박도영, 작성일 : 2026-12-19, 수정일 : 2026-12-20

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
