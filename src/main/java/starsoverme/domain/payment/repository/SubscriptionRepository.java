package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.SubscriptionEntity;
import starsoverme.domain.payment.entity.SubscriptionStatus;

import java.util.Optional;

// 작성자 : 조성식, 작성일 : 2026-12-24
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    // 이 회원에게 해당 상태의 구독이 있는지 확인 (있으면 true)
    // 메서드 이름을 규칙대로 지으면 Spring이 이름을 읽고 SQL을 만들어 줌
    // exists(있는지) + By(조건) + UserId(회원 번호가 같고) + And + Status(상태도 같은)
    // 이미 구독 중인 회원이 또 결제하는 것을 막을 때 사용
    boolean existsByUserIdAndStatus(Long userId, SubscriptionStatus status);

    // 이 회원의 해당 상태 구독 중 만료일이 가장 늦은 것 하나를 조회
    // findFirst(하나만) + By(조건) + OrderByExpiresAtDesc(만료일이 늦은 순)
    // Optional : 구독이 없을 수도 있다는 뜻
    Optional<SubscriptionEntity> findFirstByUserIdAndStatusOrderByExpiresAtDesc(Long userId, SubscriptionStatus status);
}
