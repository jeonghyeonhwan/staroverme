package starsoverme.domain.weather.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.weather.dto.AirResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
public class AirClient {

    private final RestClient restClient;
    private final String baseUrl;
    private final String apiKey;

    public AirClient(
            @Value("${data-go-kr.air-base-url}") String baseUrl,
            @Value("${data-go-kr.api-key}") String apiKey
    ) {
        // 타임아웃
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    // 시도 한 곳의 모든 측정소 값 조회
    public List<AirResponse.Item> getAirQuality(String sidoName) {
        String url = baseUrl + "/getCtprvnRltmMesureDnsty?serviceKey={key}&returnType=json"
                + "&numOfRows=300&pageNo=1&sidoName={sido}&ver=1.0";

        AirResponse result;
        try {
            result = restClient.get()
                    .uri(url, apiKey, sidoName)
                    .retrieve()
                    .body(AirResponse.class);
        } catch (RestClientException e) {
            log.error("[에어코리아 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().body() == null
                || result.response().body().items() == null) {
            log.error("[에어코리아 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        return result.response().body().items();
    }
}