package starsoverme.domain.payment.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.payment.dto.PaymentHistoryResponse;
import starsoverme.domain.payment.service.PaymentService;

import java.util.List;

// 작성자 : 조성식, 작성일 : 2026-12-25
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentHistoryApiController {
    private final PaymentService paymentService;

    // 내 결제 내역 조회
    // 회원 번호를 주소로 받지 않고 로그인 정보에서 꺼냄 -> 다른 사람의 내역을 볼 수 없음
    @GetMapping("/me")
    public ResponseEntity<List<PaymentHistoryResponse>> getMyPayments(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(paymentService.getMyPayments(userId));
    }
}