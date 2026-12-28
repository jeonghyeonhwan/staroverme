package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.SubscriptionLogEntity;

// 작성자 : 조성식, 작성일 : 2026-12-26
public interface SubscriptionLogRepository extends JpaRepository<SubscriptionLogEntity, Long> {
}
