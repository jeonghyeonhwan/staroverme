package starsoverme.domain.payment.client;

/*
// 작성자 : 조성식, 작성일 : 2026-12-22
토스 빌링키 발급 API
주소 : POST https://api.tosspayments.com/v1/billing/authorizations/issue
보낼 값 : authKey(토스에서 카드 등록 성공시 빌링키 받을 임시 인증키), customerKey(토스에서 고객 구분 키)
인증 : Authorization: Basic {시크릿키 + ":"를 Base64로 인코딩한 값}
받는 값	billingKey, customerKey, cardCompany, card.number(마스킹된 카드번호) 등
*/

// 토스페이먼츠 API 호출 담당

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.BillingKeyIssueResponse;
import starsoverme.domain.payment.dto.BillingPaymentRequest;
import starsoverme.domain.payment.dto.BillingPaymentResponse;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

@Slf4j
@Component
public class TossPaymentClient {
    private static final String BASE_URL = "https://api.tosspayments.com";
    private final RestClient restClient;

    public TossPaymentClient(@Value("${toss.secret-key}") String secretKey) {
        // 토스 인증 방식: "시크릿키:" 를 Base64 인코딩
        String encodedKey = Base64.getEncoder().encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

        // 연결 타임아웃 : 토스 서버에 연결될 때까지 최대 5초 기다림
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        // 읽기 타임아웃 : 요청을 보낸 뒤 응답이 올 때까지 최대 65초 기다림(토스 문서에 자동결제 승인은 최대 60초가 걸릴 수 있다고 함)
        // 결제는 카드사까지 다녀와야 하고, 너무 짧으면 성공한 결제의 결과를 놓칠 수 있어 넉넉하게 설정
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(65));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory) // 위에서 만든 타임아웃 설정 적용
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // 빌링키 발급 (authKey + customerKey → billingKey)
    public BillingKeyIssueResponse issueBillingKey(BillingKeyIssueRequest request) {
        log.info("[빌링키 발급 요청] customerKey : {}", request.getCustomerKey());

        BillingKeyIssueResponse response = restClient.post()
                .uri("/v1/billing/authorizations/issue")
                .body(request)
                .retrieve()
                .body(BillingKeyIssueResponse.class);

        log.info("[빌링키 발급 성공] customerKey : {}, 카드사 : {}",
                response.getCustomerKey(), response.getCardCompany());
        return response;
    }

    // 빌링키로 결제 승인
    public BillingPaymentResponse payWithBillingKey(String billingKey, BillingPaymentRequest request) {
        BillingPaymentResponse response = restClient.post()
                .uri("/v1/billing/{billingKey}", billingKey)
                .body(request)
                .retrieve()
                .body(BillingPaymentResponse.class);

        log.info("[결제 승인 성공] orderId : {}, 상태 : {}, 금액 : {}",
                response.getOrderId(), response.getStatus(), response.getTotalAmount());

        return response;
    }

    // 주문번호로 결제 결과 조회 (조회만 하므로 돈이 빠져나가지 않음)
    public BillingPaymentResponse findPayment(String orderId) {
        return restClient.get()
                .uri("/v1/payments/orders/{orderId}", orderId)
                .retrieve()
                .body(BillingPaymentResponse.class);
    }
}
