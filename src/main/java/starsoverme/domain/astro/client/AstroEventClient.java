package starsoverme.domain.astro.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.astro.dto.AstroEventResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.YearMonth;
import java.util.List;

// 한국천문연구원 천문현상 조회 API
@Slf4j
@Component
public class AstroEventClient {

    private static final String SUCCESS_CODE = "00";
    private static final int NUM_OF_ROWS = 100;     // 기본값이 10건이라 한 달치를 한 번에 받도록 지정

    private final RestClient restClient;
    private final String apiKey;

    public AstroEventClient(
            @Value("${data-go-kr-moon.astro-event-base-url}") String baseUrl,
            @Value("${data-go-kr-moon.api-key}") String apiKey
    ) {
        // 타임아웃
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        JsonMapper jsonMapper = JsonMapper.builder()
                .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)  // 0건이면 items 가 ""
                .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)        // 1건이면 item 이 배열이 아님
                .build();

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .configureMessageConverters(converters -> converters
                        .registerDefaults()
                        .withJsonConverter(new JacksonJsonHttpMessageConverter(jsonMapper)))
                .build();
        this.apiKey = apiKey;
    }

    // 한 달치 천문현상 조회 (아직 공개되지 않은 달은 빈 목록)
    public List<AstroEventResponse.Item> getAstroEventList(YearMonth month) {
        AstroEventResponse result;
        try {
            result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/getAstroEventInfo")
                            .queryParam("serviceKey", "{serviceKey}")
                            .queryParam("solYear", month.getYear())
                            .queryParam("solMonth", String.format("%02d", month.getMonthValue()))
                            .queryParam("numOfRows", NUM_OF_ROWS)
                            .queryParam("_type", "json")
                            .build(apiKey))
                    .retrieve()
                    .body(AstroEventResponse.class);
        } catch (RestClientException e) {
            // 메시지에 인증키가 든 주소가 나올 수 있어서 예외 종류만 남김
            log.error("[천문현상 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().header() == null) {
            log.error("[천문현상 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        AstroEventResponse.Header header = result.response().header();
        if (!SUCCESS_CODE.equals(header.resultCode())) {
            log.error("[천문현상 API] 에러 응답 : {} {}", header.resultCode(), header.resultMsg());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        AstroEventResponse.Body body = result.response().body();
        if (body == null || body.items() == null || body.items().item() == null) {
            return List.of();
        }

        return body.items().item();
    }
}
