package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.payment.dto.SubscriptionResponse;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionStatus;
import starsoverme.domain.payment.repository.SubscriptionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;

    // 내 구독 조회. 구독이 없는 것은 오류가 아니므로 subscribed = false로 돌려줌
    @Transactional(readOnly = true) // 조회만 하는 메서드라는 표시
    public SubscriptionResponse getMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        return subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .map(subscription -> toResponse(subscription))               // 구독이 있으면 DTO로 변환
                .orElseGet(() -> SubscriptionResponse.builder().subscribed(false).build()); // 없으면 "구독 안 함"
    }

    // 엔티티 → DTO 변환
    private SubscriptionResponse toResponse(SubscriptionEntity subscription) {
        return SubscriptionResponse.builder()
                .subscribed(true)
                .autoRenewal(subscription.isAutoRenewal())
                .startedAt(subscription.getStartedAt())
                .expiresAt(subscription.getExpiresAt())
                // 만료되는 날 다음 결제를 함. 해지했다면 다음 결제가 없으므로 null
                .nextPaymentDate(subscription.isAutoRenewal() ? subscription.getExpiresAt() : null)
                .build();
    }
}