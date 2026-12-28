package starsoverme.domain.payment.converter;

import starsoverme.domain.payment.dto.BillingKeyIssueResponse;
import starsoverme.domain.payment.dto.PaymentHistoryResponse;
import starsoverme.domain.payment.dto.SubscriptionResponse;
import starsoverme.domain.payment.entity.BillingKeyEntity;
import starsoverme.domain.payment.entity.PaymentEntity;
import starsoverme.domain.payment.entity.PaymentStatus;
import starsoverme.domain.payment.entity.SubscriptionEntity;

import java.time.LocalDate;

// 작성자 : 조성식, 작성일 : 2026-12-27
public final class PaymentConverter {
    private PaymentConverter() {
    }

    public static BillingKeyEntity toBillingKeyEntity(Long userId, BillingKeyIssueResponse billing) {
        return BillingKeyEntity.builder()
                .userId(userId)
                .customerKey(billing.getCustomerKey())
                .billingKey(billing.getBillingKey())
                .cardCompany(billing.getCardCompany())
                .maskedCardNumber(billing.getCard().getNumber())
                .build();
    }

    public static PaymentHistoryResponse toHistoryResponse(PaymentEntity payment) {
        LocalDate periodStart = null;
        LocalDate periodEnd = null;

        // 결제가 완료된 것만 이용 기간이 있음
        if (payment.getStatus() == PaymentStatus.DONE) {
            periodStart = payment.getPaidAt().toLocalDate();
            periodEnd = periodStart.plusMonths(1).minusDays(1);
        }

        return PaymentHistoryResponse.builder()
                .paymentId(payment.getPaymentId())
                .description(payment.getDescription())
                .amount(payment.getAmount())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .requestedAt(payment.getRequestedAt())
                .paidAt(payment.getPaidAt())
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .build();
    }

    public static SubscriptionResponse toSubscriptionResponse(SubscriptionEntity subscription) {
        return SubscriptionResponse.builder()
                .subscribed(true)
                .autoRenewal(subscription.isAutoRenewal())
                // 갱신한 적이 있으면 마지막 갱신일부터가 이번 이용 기간
                .startedAt(subscription.getRenewedAt() != null ? subscription.getRenewedAt() : subscription.getStartedAt())
                .expiresAt(subscription.getExpiresAt())
                .nextPaymentDate(subscription.isAutoRenewal() ? subscription.getExpiresAt() : null)
                .build();
    }
}
