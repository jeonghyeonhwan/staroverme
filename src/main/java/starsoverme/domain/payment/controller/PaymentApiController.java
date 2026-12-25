package starsoverme.domain.payment.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.config.security.JwtUtil;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.CustomerKeyResponse;
import starsoverme.domain.payment.service.PaymentService;

// 작성자 : 조성식, 작성일 : 2026-12-24
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/billing-keys")
public class PaymentApiController {
    private final PaymentService paymentService;
    private final JwtUtil jwtUtil;

    // 빌링키 발급 + 첫 결제
    @PostMapping
    public ResponseEntity<Void> issueBillingKey(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BillingKeyIssueRequest request) {

        /*paymentService.subscribe(userId, request);
        return ResponseEntity.ok().build();*/
        String role = paymentService.subscribe(userId, request);//결재 후 회원 등급 받음

        // 토큰에 적힌 등급은 저절로 바뀌지 않으므로, 바뀐 등급으로 토큰을 새로 만듦
        String accessToken = jwtUtil.generateToken(userId, role);
        ResponseCookie cookie = jwtUtil.createAccessTokenCookie(accessToken);

        // 이름이 같은 쿠키(accessToken)를 보내면 브라우저가 예전 것을 새것으로 바꿈
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    // 고객키 받기(고객키가 없으면 새로 저장하므로 GET이 아니라 POST 사용)
    @PostMapping("/customer-key")
    public ResponseEntity<CustomerKeyResponse> getOrCreateCustomerKey(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(paymentService.getOrCreateCustomerKey(userId));
    }
}
