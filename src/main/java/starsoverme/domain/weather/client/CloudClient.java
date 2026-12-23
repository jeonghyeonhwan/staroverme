package starsoverme.domain.weather.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import starsoverme.domain.weather.dto.CloudResponse;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;

// Open-Meteo 구름량 조회 API
@Slf4j
@Component
public class CloudClient {

    private final RestClient restClient = RestClient.create();

    @Value("${open-meteo.base-url}")
    private String baseUrl;

    // 위치 한 곳의 시간별 구름량 조회 (기상청 예보 기간을 덮도록 6일치)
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