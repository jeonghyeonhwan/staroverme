package starsoverme.domain.astro.dto;

import java.util.List;

// 한국천문연구원 천문현상 응답
public record AstroEventResponse(Response response) {

    public record Response(Header header, Body body) {
    }

    public record Header(String resultCode, String resultMsg) {
    }

    // 데이터가 없는 달은 items 가 null
    public record Body(Items items, int totalCount) {
    }

    public record Items(List<Item> item) {
    }

    // locdate 는 일별 현상이면 20261214(숫자), 월 요약이면 "202612  "(문자열)
    // astroTitle 은 월 요약에만 있고, 일별 현상의 이름은 astroEvent 에 있음
    public record Item(String locdate, String astroTime, String astroTitle, String astroEvent) {
    }
}
