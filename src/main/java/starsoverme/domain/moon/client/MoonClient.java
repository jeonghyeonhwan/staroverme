package starsoverme.domain.moon.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.moon.dto.MoonAgeResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

// 한국천문연구원 월령 조회 API
@Slf4j
@Component
public class MoonClient {

    private static final String SUCCESS_CODE = "00";

    private final RestClient restClient;
    private final String apiKey;

    public MoonClient(
            @Value("${data-go-kr-moon.moon-age-base-url}") String baseUrl,
            @Value("${data-go-kr-moon.api-key}") String apiKey
    ) {
        // 타임아웃
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.apiKey = apiKey;
    }

    // 하루의 월령 조회 URL 제작
    public BigDecimal getMoonAge(LocalDate date) {
        MoonAgeResponse result;
        try {
            result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/getLunPhInfo")
                            .queryParam("serviceKey", "{serviceKey}")
                            .queryParam("solYear", date.getYear())
                            .queryParam("solMonth", String.format("%02d", date.getMonthValue()))
                            .queryParam("solDay", String.format("%02d", date.getDayOfMonth()))
                            .queryParam("_type", "json")
                            .build(apiKey))
                    .retrieve()
                    .body(MoonAgeResponse.class);
        } catch (RestClientException e) {
            // 메시지에 인증키가 든 주소가 나올 수 있어서 예외 종류만 남김
            log.error("[월령 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().header() == null) {
            log.error("[월령 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        MoonAgeResponse.Header header = result.response().header();
        if (!SUCCESS_CODE.equals(header.resultCode())) {
            log.error("[월령 API] 에러 응답 : {} {}", header.resultCode(), header.resultMsg());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        MoonAgeResponse.Body body = result.response().body();
        if (body == null || body.items() == null || body.items().item() == null
                || body.items().item().lunAge() == null) {
            log.error("[월령 API] 조회 결과 없음");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        return body.items().item().lunAge();
    }
}