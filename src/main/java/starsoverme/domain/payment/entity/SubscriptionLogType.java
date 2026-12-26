package starsoverme.domain.payment.entity;

// 작성자 : 조성식, 작성일 : 2026-12-26
// 구독 이력 유형
public enum SubscriptionLogType {
    PAY,     // 첫 구독 결제
    RENEW,   // 자동 갱신 결제
    CANCEL,  // 해지
    RESUME,  // 해지 취소(다시 시작)
    EXPIRE   // 만료
}