package starsoverme.domain.weather.dto;

import java.util.List;

public record AirResponse(Response response) {

    public record Response(Header header, Body body) {
    }

    public record Header(String resultCode, String resultMsg) {
    }

    public record Body(List<Item> items) {
    }

    public record Item(String stationName, String pm10Value, String pm25Value) {
    }
}