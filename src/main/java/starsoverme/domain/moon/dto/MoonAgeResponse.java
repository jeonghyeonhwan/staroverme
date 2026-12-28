package starsoverme.domain.moon.dto;

import java.math.BigDecimal;

// 한국천문연구원 월령 응답
public record MoonAgeResponse(Response response) {

    public record Response(Header header, Body body) {
    }

    public record Header(String resultCode, String resultMsg) {
    }

    public record Body(Items items) {
    }

    // 하루만 조회하므로 item 은 한 개
    public record Items(Item item) {
    }

    public record Item(BigDecimal lunAge) {
    }
}