package starsoverme.domain.weather;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import starsoverme.domain.weather.client.WeatherClient;

@SpringBootTest(classes = WeatherClient.class)
class KmaWeatherClientTest {

    @Autowired
    private WeatherClient kmaWeatherClient;

    @Test
    void seoul() {
        kmaWeatherClient.getForecast(60, 127).stream()
                .filter(item -> item.category().equals("TMP")
                        || item.category().equals("REH")
                        || item.category().equals("POP"))
                .limit(9)
                .forEach(System.out::println);
    }
}