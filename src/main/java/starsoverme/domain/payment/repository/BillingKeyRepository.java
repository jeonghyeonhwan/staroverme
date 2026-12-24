package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.BillingKeyEntity;

// 작성자 : 조성식, 작성일 : 2026-12-24
// JpaRepository<다룰 엔티티, 그 엔티티의 PK 타입>
// 상속만 하면 save(저장), findById(번호로 찾기) 같은 기본 메서드를 바로 쓸 수 있음
// 실제 동작하는 코드는 Spring이 서버를 켤 때 자동으로 만들어 줌
public interface BillingKeyRepository extends JpaRepository<BillingKeyEntity, Long> {
}
