package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// 작성자 : 조성식, 작성일 : 2026-12-24
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    // 이 회원에게 해당 상태의 구독이 있는지 확인 (있으면 true) 이미 구독 중인 회원이 또 결제하는 것을 막을 때 사용
    boolean existsByUserIdAndStatus(Long userId, SubscriptionStatus status);

    // 이 회원의 해당 상태 구독 중 만료일이 가장 늦은 것 하나를 조회
    Optional<SubscriptionEntity> findFirstByUserIdAndStatusOrderByExpiresAtDesc(Long userId, SubscriptionStatus status);

    // 자동 갱신을 해지했고, 만료일이 기준 시각보다 앞선 구독 조회
    List<SubscriptionEntity> findByStatusAndAutoRenewalFalseAndExpiresAtLessThan(
            SubscriptionStatus status, LocalDateTime time);

    // 자동 갱신 중이고, 만료일이 기준 시각보다 앞선 구독 조회
    List<SubscriptionEntity> findByStatusAndAutoRenewalTrueAndExpiresAtLessThan(
            SubscriptionStatus status, LocalDateTime time);

    // 만료일이 start 이상, end 미만인 구독 조회
    List<SubscriptionEntity> findByStatusAndExpiresAtGreaterThanEqualAndExpiresAtLessThan(
            SubscriptionStatus status, LocalDateTime start, LocalDateTime end);
}
