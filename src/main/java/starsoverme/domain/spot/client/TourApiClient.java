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

        Map<String, Object> body = (Map<String, Object>) response.get("response");
        Map<String, Object> bodyMap = (Map<String, Object>) body.get("body");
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

        Map body = (Map) ((Map) response.get("response")).get("body");
        Map items = (Map) body.get("items");
        if (items == null) {
            return null;
        }

        Object item = items.get("item");
        Map detail = item instanceof List<?> list
                ? (Map) list.get(0)
                : (Map) item;

        Object overview = detail.get("overview");
        return overview == null ? null : String.valueOf(overview);
    }
}