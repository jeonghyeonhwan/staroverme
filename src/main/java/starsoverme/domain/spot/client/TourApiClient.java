package starsoverme.domain.spot.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Component
public class TourApiClient {

    private final RestClient restClient = RestClient.create();

    @Value("${tour-api.service-key}")
    private String serviceKey;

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

    private Long findRegionId(String address) {
        if (address == null) {
            return null;
        }
        if (address.startsWith("서울")) return 1L;
        if (address.contains("춘천")) return 2L;
        if (address.startsWith("강원")) return 3L;
        if (address.startsWith("경상북도") || address.startsWith("경북")) return 4L;
        if (address.startsWith("대전")) return 5L;
        if (address.startsWith("충청북도") || address.startsWith("충북")) return 6L;
        if (address.startsWith("전북") || address.startsWith("전라북도")) return 7L;
        if (address.startsWith("대구")) return 8L;
        if (address.startsWith("부산")) return 9L;
        if (address.startsWith("제주")) return 10L;
        return null;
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

