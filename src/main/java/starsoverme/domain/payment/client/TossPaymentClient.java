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
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import starsoverme.domain.payment.dto.BillingKeyIssueRequest;
import starsoverme.domain.payment.dto.BillingKeyIssueResponse;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j //Lombok의 Logger 필드를 자동으로 생성
@Component
public class TossPaymentClient {//토스 서버에 요청을 보내는 클래스
    private static final String BASE_URL = "https://api.tosspayments.com";
    private final RestClient restClient;

    // application.yaml 의 toss.secret-key 주입
    public TossPaymentClient(@Value("${toss.secret-key}") String secretKey) {
        // 토스 인증 방식: "시크릿키:" 를 Base64 인코딩
        String encodedKey = Base64.getEncoder().encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

        this.restClient = RestClient.builder()
                                    .baseUrl(BASE_URL)
                                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedKey) // 토스 요청시 자동으로 붙일 기본 헤더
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
}
