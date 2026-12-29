package starsoverme.domain.spot.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class TourApiClient {

    private final RestClient restClient;

    @Value("${tour-api.service-key}")
    private String serviceKey;

    public TourApiClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public List<Map<String, Object>> searchKeyword(String keyword) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://apis.data.go.kr/B551011/KorService2/searchKeyword2")
                .queryParam("serviceKey", serviceKey)
                .queryParam("MobileOS", "ETC")
                .queryParam("MobileApp", "StarsOverMe")
                .queryParam("_type", "json")
                .queryParam("keyword", URLEncoder.encode(keyword, StandardCharsets.UTF_8))
                .queryParam("numOfRows", 100)
                .queryParam("pageNo", 1)
                .build(true)
                .toUri();

        Map<String, Object> response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            return List.of();
        }

        // 오류 응답에는 response나 body가 없을 수 있음
        if (!(response.get("response") instanceof Map<?, ?> body)
                || !(body.get("body") instanceof Map<?, ?> bodyMap)) {
            return List.of();
        }
        Object itemsObject = bodyMap.get("items");

        if (!(itemsObject instanceof Map)) {
            return List.of();
        }

        Map<String, Object> items = (Map<String, Object>) itemsObject;
        Object itemObject = items.get("item");

        if (itemObject instanceof List) {
            return (List<Map<String, Object>>) itemObject;
        }

        if (itemObject instanceof Map) {
            return List.of((Map<String, Object>) itemObject);
        }

        return List.of();
    }

    public String getOverview(String contentId) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://apis.data.go.kr/B551011/KorService2/detailCommon2")
                .queryParam("serviceKey", serviceKey)
                .queryParam("MobileOS", "ETC")
                .queryParam("MobileApp", "StarsOverMe")
                .queryParam("_type", "json")
                .queryParam("contentId", contentId)
                .build()
                .encode()
                .toUri();

        Map response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            return null;
        }

        if (!(response.get("response") instanceof Map<?, ?> responseMap)
                || !(responseMap.get("body") instanceof Map<?, ?> body)
                || !(body.get("items") instanceof Map<?, ?> items)) {
            return null;
        }

        Object item = items.get("item");
        if (item instanceof List<?> list) {
            item = list.isEmpty() ? null : list.get(0);
        }
        if (!(item instanceof Map<?, ?> detail)) {
            return null;
        }

        Object overview = detail.get("overview");
        return overview == null ? null : String.valueOf(overview);
    }
}