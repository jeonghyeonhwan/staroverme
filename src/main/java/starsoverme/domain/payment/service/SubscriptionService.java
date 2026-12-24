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

// 작성자 : 조성식, 작성일 : 2026-12-24
@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;

    // 내 구독 조회
    @Transactional(readOnly = true)
    public SubscriptionResponse getMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        return subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .map(subscription -> toResponse(subscription))
                .orElseGet(() -> SubscriptionResponse.builder().subscribed(false).build());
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