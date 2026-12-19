package starsoverme.domain.auth.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "`user`")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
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

    // Setter
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }
}
