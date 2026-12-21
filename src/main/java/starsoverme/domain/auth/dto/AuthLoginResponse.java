package starsoverme.domain.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AuthLoginResponse {
    private Long userId;
    private String email;
    private String nickname;
    private String role;
    private String status;
    private String suspendReason;
    private boolean activityAlarm = true;
    private boolean subscriptionAlarm = true;
    private boolean spotAlarm = true;
    private LocalDateTime withdrawnAt;
    private String accessToken;

    @Builder
    private AuthLoginResponse(String email,
                              String nickname,
                              String role,
                              String status,
                              String suspendReason,
                              String accessToken) {
        this.email = email;
        this.nickname = nickname;
        this.role = role;
        this.status = status;
        this.suspendReason = suspendReason;
        this.accessToken = accessToken;
    }
}
