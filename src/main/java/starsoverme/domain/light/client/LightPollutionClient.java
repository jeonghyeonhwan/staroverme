package starsoverme.domain.light.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

// lightpollutionmap.info 래스터 조회 API
// 문서 : https://www.lightpollutionmap.info/api-html/doc-rasterquery.html
// 하루 1,000회 제한, 에러도 HTTP 200 + 평문으로 내려옴

@Slf4j
@Component
public class LightPollutionClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String layer;

    public LightPollutionClient(
            @Value("${light-pollution.base-url}") String baseUrl,
            @Value("${light-pollution.api-key}") String apiKey,
            @Value("${light-pollution.layer}") String layer
    ) {
        // 외부 서버가 응답하지 않을 때 무한 대기하지 않도록 타임아웃 설정
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.apiKey = apiKey;
        this.layer = layer;
    }

    // 한 지점의 빛공해 값 조회 (qd 는 경도,위도 순서)
    public BigDecimal getPointValue(BigDecimal latitude, BigDecimal longitude) {
        String body;
        try {
            body = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("ql", layer)
                            .queryParam("qt", "point")
                            .queryParam("qd", longitude.toPlainString() + "," + latitude.toPlainString())
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException e) {
            // 메시지에는 에러 응답 본문이 들어가고, 본문에 인증키가 담겨 올 수 있어 예외 종류만 남김
            log.error("[빛공해 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.LIGHT_POLLUTION_API_ERROR);
        }

        if (body == null || body.isBlank()) {
            log.error("[빛공해 API] 빈 응답");
            throw new BusinessException(ErrorCode.LIGHT_POLLUTION_API_ERROR);
        }

        try {
            return new BigDecimal(body.trim()).setScale(3, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            // 숫자가 아니면 API 에러 메시지 (인증 실패, 하루 호출 수 초과 등)
            log.error("[빛공해 API] 에러 응답 : {}", body.trim());
            throw new BusinessException(ErrorCode.LIGHT_POLLUTION_API_ERROR);
        }
    }
}
