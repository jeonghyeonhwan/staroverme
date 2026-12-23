package starsoverme.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

// 회원 목록 中 1개
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class AdminUserSummaryResponse {
    private Long userId;
    private String nickname;
    private String email;
    private String role;
    private String status;
    private String suspendReason;
    private LocalDateTime createdAt;

//    private Long postCount;
//TODO    private Long reportedPostCount;
}
