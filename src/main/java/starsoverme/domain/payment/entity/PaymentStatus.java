package starsoverme.domain.payment.entity;

// 작성자 : 조성식, 작성일 : 2026-12-24
public enum PaymentStatus {
    READY,    // 결제 요청 전 (카드 등록 후 결제 전 처음 상태)
    DONE,
    FAILED
}
