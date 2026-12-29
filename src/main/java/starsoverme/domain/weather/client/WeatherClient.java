package starsoverme.domain.weather.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.weather.dto.ForecastResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

// 기상청 단기예보 조회 API
@Slf4j
@Component
public class WeatherClient {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    private static final String SUCCESS_CODE = "00";

    private final RestClient restClient;
    private final String apiKey;

    public WeatherClient(
            @Value("${data-go-kr.kma-base-url}") String baseUrl,
            @Value("${data-go-kr.api-key}") String apiKey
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

    // 격자 한 곳의 단기예보 조회
    public List<ForecastResponse.Item> getForecast(int gridX, int gridY) {
        LocalDateTime baseAt = findLatestBaseAt(LocalDateTime.now(KOREA));

        ForecastResponse result;
        try {
            result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/getVilageFcst")
                            .queryParam("serviceKey", "{serviceKey}")
                            .queryParam("dataType", "JSON")
                            .queryParam("numOfRows", 1500)
                            .queryParam("pageNo", 1)
                            .queryParam("base_date", baseAt.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
                            .queryParam("base_time", baseAt.format(DateTimeFormatter.ofPattern("HHmm")))
                            .queryParam("nx", gridX)
                            .queryParam("ny", gridY)
                            .build(apiKey))
                    .retrieve()
                    .body(ForecastResponse.class);
        } catch (RestClientException e) {
            // 메시지에 인증키가 든 주소가 나올 수 있어서 예외 종류만 남김
            log.error("[기상청 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().header() == null) {
            log.error("[기상청 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        ForecastResponse.Header header = result.response().header();
        if (!SUCCESS_CODE.equals(header.resultCode())) {
            log.error("[기상청 API] 에러 응답 : {} {}", header.resultCode(), header.resultMsg());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        ForecastResponse.Body body = result.response().body();
        if (body == null || body.items() == null || body.items().item() == null) {
            log.error("[기상청 API] 예보 목록이 없는 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }
        return body.items().item();
    }

    // 가장 최근 발표 시각 (02, 05, 08, 11, 14, 17, 20, 23시), 발표 후 15분은 지나야 조회
    static LocalDateTime findLatestBaseAt(LocalDateTime now) {
        LocalDateTime available = now.minusMinutes(15);
        int hoursAfterBase = (available.getHour() + 1) % 3;

        return available.minusHours(hoursAfterBase).withMinute(0).withSecond(0).withNano(0);
    }
}