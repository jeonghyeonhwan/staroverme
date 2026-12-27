package starsoverme.domain.moon.dto;

// 한국천문연구원 출몰시각 응답
public record MoonRiseSetResponse(Response response) {

    public record Response(Header header, Body body) {
    }

    public record Header(String resultCode, String resultMsg) {
    }

    public record Body(Items items) {
    }

    // 하루, 한 위치만 조회하므로 item 은 한 개
    public record Items(Item item) {
    }

    // 시각은 "2112  "(시분 + 공백) 형태의 문자열, 달이 뜨거나 지지 않는 날은 "----  "
    public record Item(String moonrise, String moonset) {
    }
}
