package starsoverme.config.weather;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// @Scheduled 를 쓸 수 있게 켜는 설정
@Configuration
@EnableScheduling
public class WeatherConfig {
}