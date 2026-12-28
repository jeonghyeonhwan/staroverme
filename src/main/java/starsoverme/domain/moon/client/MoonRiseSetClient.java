package starsoverme.domain.moon.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.moon.dto.MoonRiseSetResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// 한국천문연구원 위치별 해달 출몰시각 조회 API
@Slf4j
@Component
public class MoonRiseSetClient {

    private static final String SUCCESS_CODE = "00";

    private final RestClient restClient;
    private final String apiKey;

    public MoonRiseSetClient(
            @Value("${data-go-kr-moon.moon-rise-set-base-url}") String baseUrl,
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

    // 한 위치의 하루 월출, 월몰 시각 조회
    public MoonRiseSetResponse.Item getMoonRiseSet(LocalDate date, BigDecimal latitude, BigDecimal longitude) {
        MoonRiseSetResponse result;
        try {
            result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/getLCRiseSetInfo")
                            .queryParam("serviceKey", "{serviceKey}")
                            .queryParam("locdate", date.format(DateTimeFormatter.BASIC_ISO_DATE))
                            .queryParam("longitude", longitude.toPlainString())
                            .queryParam("latitude", latitude.toPlainString())
                            .queryParam("dnYn", "Y")    // 좌표가 실수 형태(37.5665)라는 표시
                            .queryParam("_type", "json")
                            .build(apiKey))
                    .retrieve()
                    .body(MoonRiseSetResponse.class);
        } catch (RestClientException e) {
            // 메시지에 인증키가 든 주소가 나올 수 있어서 예외 종류만 남김
            log.error("[출몰시각 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().header() == null) {
            log.error("[출몰시각 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        MoonRiseSetResponse.Header header = result.response().header();
        if (!SUCCESS_CODE.equals(header.resultCode())) {
            log.error("[출몰시각 API] 에러 응답 : {} {}", header.resultCode(), header.resultMsg());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        MoonRiseSetResponse.Body body = result.response().body();
        if (body == null || body.items() == null || body.items().item() == null) {
            log.error("[출몰시각 API] 조회 결과 없음");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        return body.items().item();
    }
}
