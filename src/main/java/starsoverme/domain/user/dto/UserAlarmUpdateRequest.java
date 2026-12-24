package starsoverme.domain.user.dto;
// 작성자 : 박도영, 작성일 : 2026-12-23

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 알림 수신 설정 (값이 빠지면 꺼짐으로 저장되지 않도록 Boolean + @NotNull 로 검사)
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserAlarmUpdateRequest {
    @NotNull(message = "활동 알림 수신 여부를 입력해주세요.")
    private Boolean activityAlarm;

    @NotNull(message = "구독 알림 수신 여부를 입력해주세요.")
    private Boolean subscriptionAlarm;

    @NotNull(message = "관측 알림 수신 여부를 입력해주세요.")
    private Boolean spotAlarm;
}
