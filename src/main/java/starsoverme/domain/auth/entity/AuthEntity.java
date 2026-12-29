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
import java.util.UUID;

@Entity
@Table(name = "`user`")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString(exclude = "password")
public class AuthEntity {
    public static final String WITHDRAWN_NICKNAME = "탈퇴한 회원";
    private static final int EMAIL_LENGTH = 100;        // email 컬럼 길이
    private static final int WITHDRAWN_HASH_LENGTH = 5; // 탈퇴 시 이메일·닉네임 뒤에 붙이는 해시 길이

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

    // 회원 탈퇴 (논리 삭제) : 상태와 탈퇴일을 기록하고, 같은 이메일·닉네임으로 재가입할 수 있게 둘 다 변경
    public void withdraw() {
        this.status = "WITHDRAWN";
        this.withdrawnAt = LocalDateTime.now();

        // star@test.com → star@test.com_3f9a1, 별지기 → 탈퇴한 회원_3f9a1
        String suffix = "_" + UUID.randomUUID().toString().substring(0, WITHDRAWN_HASH_LENGTH);
        int maxLength = EMAIL_LENGTH - suffix.length();     // 컬럼 길이를 넘으면 원래 이메일 뒷부분을 자름
        this.email = (email.length() > maxLength ? email.substring(0, maxLength) : email) + suffix;
        this.nickname = WITHDRAWN_NICKNAME + suffix;
    }

    public boolean isWithdrawn() {
        return "WITHDRAWN".equals(status);
    }

    // 다른 회원에게 보여줄 닉네임
    public String getDisplayNickname() {
        return isWithdrawn() ? WITHDRAWN_NICKNAME : nickname;
    }

    public void changeStatus(String status, String suspendReason) {
        this.status = status;
        this.suspendReason = suspendReason;
    }

    // 토스 고객키(구독 버튼 클릭시 UUID 회원당 한 번만 생성)
    public void assignCustomerKey(String customerKey) {
        if (this.customerKey == null) {
            this.customerKey = customerKey;
        }
    }

    // 회원 등급 변경
    public void changeRole(String role) {
        this.role = role;
    }
}
