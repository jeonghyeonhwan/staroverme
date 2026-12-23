package starsoverme.domain.weather.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.weather.dto.AirResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;

// 에어코리아 미세먼지 조회 API
@Slf4j
@Component
public class AirClient {

    private final RestClient restClient = RestClient.create();

    @Value("${data-go-kr.air-base-url}")
    private String baseUrl;

    @Value("${data-go-kr.api-key}")
    private String apiKey;

    // 시도 한 곳의 모든 측정소 값 조회 (sidoName 예 : 서울, 강원)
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
            // 메시지에 인증키가 든 주소가 나올 수 있어서 예외 종류만 남김
            log.error("[에어코리아 API] 호출 실패 : {}", e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.response() == null || result.response().body() == null) {
            log.error("[에어코리아 API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        return result.response().body().items();
    }
}