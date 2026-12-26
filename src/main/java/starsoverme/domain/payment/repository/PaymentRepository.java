package starsoverme.domain.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.payment.entity.PaymentEntity;

import java.util.List;

// 작성자 : 조성식, 작성일 : 2026-12-24
public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    // 이 회원의 결제 기록을 모두 조회. 번호가 큰 것(최근 것)부터 정렬
    List<PaymentEntity> findByUserIdOrderByPaymentIdDesc(Long userId);

    // 같은 주문번호로 결제를 시도한 적이 있는지 확인
    boolean existsByOrderId(String orderId);
}
