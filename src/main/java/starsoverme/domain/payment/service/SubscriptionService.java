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

import java.time.LocalDateTime;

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

    // 구독 해지
    @Transactional // 값을 바꾸므로 readOnly를 붙이지 않음
    public SubscriptionResponse cancelMySubscription(Long userId) {
        // 1. 로그인 확인
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        // 2. 이용 중인 구독을 찾음. 없으면 오류
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 3. 이미 해지했으면 중단 (처음 해지한 시각이 바뀌지 않게 함)
        if (!subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.ALREADY_CANCELED_SUBSCRIPTION);
        }

        // 4. 해지. save()가 없어도 메서드가 끝날 때 자동으로 저장됨 (변경 감지)
        subscription.cancelAutoRenewal();

        // 5. 바뀐 구독 상태를 돌려줌
        return toResponse(subscription);
    }

    // 구독 해지 되돌리기
    @Transactional
    public SubscriptionResponse resumeMySubscription(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        // 만료일이 지난 구독은 제외 : 만료 처리가 되기 전이라 아직 ACTIVE일 수 있음
        // filter : 조건에 맞지 않으면 구독이 없는 것으로 처리
        SubscriptionEntity subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByExpiresAtDesc(userId, SubscriptionStatus.ACTIVE)
                .filter(found -> found.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 이미 자동 갱신 중이면 되돌릴 것이 없음
        if (subscription.isAutoRenewal()) {
            throw new BusinessException(ErrorCode.NOT_CANCELED_SUBSCRIPTION);
        }

        subscription.resumeAutoRenewal(); // 변경 감지로 자동 저장
        return toResponse(subscription);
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