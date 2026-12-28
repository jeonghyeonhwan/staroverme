package starsoverme.domain.payment.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

// 작성자 : 조성식, 작성일 : 2026-12-24
// 내 구독 상태를 화면에 알려 주는 DTO
@Getter
@Builder
public class SubscriptionResponse {
    private boolean subscribed;
    private boolean autoRenewal;
    private LocalDateTime startedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime nextPaymentDate; // 다음 결제일 (마이페이지가 이 이름으로 읽으므로 바꾸면 안 됨)
}
