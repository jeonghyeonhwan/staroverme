package starsoverme.domain.weather.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.weather.dto.CloudResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.time.Duration;

// Open-Meteo 구름량 조회 API
@Slf4j
@Component
public class CloudClient {

    private final RestClient restClient;
    private final String baseUrl;

    public CloudClient(@Value("${open-meteo.base-url}") String baseUrl) {
        // 타임아웃
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
        this.baseUrl = baseUrl;
    }

    public CloudResponse.Hourly getCloudCover(BigDecimal latitude, BigDecimal longitude) {
        String url = baseUrl + "?latitude={lat}&longitude={lon}"
                + "&hourly=cloud_cover&timezone=Asia/Seoul&forecast_days=6";

        CloudResponse result;
        try {
            result = restClient.get()
                    .uri(url, latitude, longitude)
                    .retrieve()
                    .body(CloudResponse.class);
        } catch (RestClientException e) {
            log.error("[Open-Meteo API] 호출 실패 : {}", e.getMessage());
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        if (result == null || result.hourly() == null) {
            log.error("[Open-Meteo API] 빈 응답");
            throw new BusinessException(ErrorCode.WEATHER_API_ERROR);
        }

        return result.hourly();
    }
}