package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.BillingKeyEntity;

import java.util.Optional;

// 작성자 : 조성식, 작성일 : 2026-12-24
public interface BillingKeyRepository extends JpaRepository<BillingKeyEntity, Long> {
    // 이 회원이 가장 최근에 등록한 빌링키 조회
    Optional<BillingKeyEntity> findFirstByUserIdOrderByBillingKeyIdDesc(Long userId);
}
