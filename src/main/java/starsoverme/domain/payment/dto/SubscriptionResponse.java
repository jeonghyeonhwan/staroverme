package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

// 내 구독 상태를 화면에 알려 주는 DTO
@Getter
@Builder
public class SubscriptionResponse {
    private boolean subscribed;            // 구독 중인지
    private boolean autoRenewal;           // 다음 달에 자동으로 결제되는지
    private LocalDateTime startedAt;       // 구독 시작일
    private LocalDateTime expiresAt;       // 만료일
    private LocalDateTime nextPaymentDate; // 다음 결제일 (마이페이지가 이 이름으로 읽으므로 바꾸면 안 됨)
}
