package starsoverme.domain.moon.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import starsoverme.domain.moon.client.MoonClient;
import starsoverme.domain.moon.repository.MoonRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MoonService {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final MoonClient moonClient;
    private final MoonRepository moonRepository;

    @Transactional
    public void collectMoonAge() {
        // 1. 오늘 날짜 구하기
        LocalDate today = LocalDate.now(KOREA);

        // 2. 오늘의 월령을 API로 가져오기 (1회 호출)
        BigDecimal moonAge = moonClient.getMoonAge(today);

        // 3. DB에서 오늘 0시 ~ 24시 전까지의 날씨 행 모두 가져오기
        List<WeatherInfoEntity> weatherList = moonRepository
                .findAllByTargetAtGreaterThanEqualAndTargetAtLessThan(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay());    // 2026-12-26 00:00:00 ~ 2026-12-27 00:00:00

        // 4. 모든 행에 같은 월령 넣기 (메서드가 끝나면 자동 저장)
        for (WeatherInfoEntity weather : weatherList) {
            weather.updateMoonAge(moonAge);
        }
        log.info("[월령 수집] {} : {} ({}건)", today, moonAge, weatherList.size());
    }

}
