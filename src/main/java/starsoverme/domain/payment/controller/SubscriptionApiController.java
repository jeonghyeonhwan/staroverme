package starsoverme.domain.payment.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.payment.dto.SubscriptionResponse;
import starsoverme.domain.payment.service.SubscriptionService;

// 작성자 : 조성식, 작성일 : 2026-12-24
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscriptions")
public class SubscriptionApiController {
    private final SubscriptionService subscriptionService;

    // 내 구독 조회
    @GetMapping("/me")
    public ResponseEntity<SubscriptionResponse> getMySubscription(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(subscriptionService.getMySubscription(userId));
    }
}
