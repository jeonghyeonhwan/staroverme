package starsoverme.domain.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionLogEntity;
import starsoverme.domain.payment.entity.SubscriptionLogType;
import starsoverme.domain.payment.repository.SubscriptionLogRepository;

// 작성자 : 조성식, 작성일 : 2026-12-26
@Service
@RequiredArgsConstructor
public class SubscriptionLogService {
    private final SubscriptionLogRepository subscriptionLogRepository;

    // 구독 이력 한 줄 저장
    public void saveLog(SubscriptionEntity subscription, Long paymentId,
                        SubscriptionLogType logType, String detail) {
        subscriptionLogRepository.save(SubscriptionLogEntity.builder()
                .userId(subscription.getUserId())
                .subscriptionId(subscription.getSubscriptionId())
                .paymentId(paymentId)
                .logType(logType)
                .detail(detail)
                .build());
    }
}