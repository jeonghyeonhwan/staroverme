package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.PaymentEntity;

// 작성자 : 조성식, 작성일 : 2026-12-24
public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
}
