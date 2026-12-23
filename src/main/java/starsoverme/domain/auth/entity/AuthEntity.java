package starsoverme.domain.auth.entity;
// 작성자 : 박도영, 작성일 : 2026-12-19

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "`user`")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString(exclude = "password")
public class AuthEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    private String email;
    private String password;
    private String nickname;
    private String role = "FREE";
    private String status = "ACTIVE";
    private String suspendReason;
    @Column(name = "is_activity_alarm")
    private boolean activityAlarm = true;
    @Column(name = "is_subscription_alarm")
    private boolean subscriptionAlarm = true;
    @Column(name = "is_spot_alarm")
    private boolean spotAlarm = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime withdrawnAt;
    private String customerKey; // 카드 등록전 고객코드 구독 진입 시 부여(조성식 2026-12-11)
    @Column(length = 500)
    private String profileImageUrl; // 프로필 사진 경로, 없으면 null (박도영 2026-12-23)

    @Builder
    private AuthEntity(
            String email,
            String password,
            String nickname
    ) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    // 닉네임 변경 (박도영 2026-12-23)
    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }

    // 알림 수신 설정 변경 (박도영 2026-12-23)
    public void changeAlarms(
            boolean activityAlarm,
            boolean subscriptionAlarm,
            boolean spotAlarm
    ) {
        this.activityAlarm = activityAlarm;
        this.subscriptionAlarm = subscriptionAlarm;
        this.spotAlarm = spotAlarm;
    }

    // 프로필 사진 변경 (박도영 2026-12-23)
    public void changeProfileImage(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    // 회원 탈퇴 : 회원 정보는 남기고 이메일·닉네임은 알아볼 수 없게 바꿈 (박도영 2026-12-23)
    public void withdraw(String anonymousEmail) {
        this.email = anonymousEmail;
        this.nickname = "탈퇴한 회원";
        this.profileImageUrl = null;
        this.status = "WITHDRAWN";
        this.withdrawnAt = LocalDateTime.now();
    }

    public void changeStatus(String status, String suspendReason) {
        this.status = status;
        this.suspendReason = suspendReason;
    }
}
