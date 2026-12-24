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

@RestController // 브라우저의 요청을 받고, 화면이 아니라 데이터(JSON)로 응답하는 클래스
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
