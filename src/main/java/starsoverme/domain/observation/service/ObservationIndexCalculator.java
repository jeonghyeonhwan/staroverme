package starsoverme.domain.observation.service;

import starsoverme.domain.weather.entity.WeatherInfoEntity;

import java.math.BigDecimal;
import java.util.OptionalInt;

// 관측지수 계산식 (총 100점, 항목별 비율은 0~1 로 제한)
// 구름량 30 + 광공해 20 + 월령 15 + 강수확률 15 + 습도 10 + 미세먼지 5 + 초미세먼지 5 (기온은 제외)
public class ObservationIndexCalculator {

    private static final int CLOUD_POINT = 30;
    private static final int LIGHT_POINT = 20;
    private static final int MOON_POINT = 15;
    private static final int RAIN_POINT = 15;
    private static final int HUMIDITY_POINT = 10;
    private static final int PM10_POINT = 5;
    private static final int PM25_POINT = 5;

    // 0점이 되는 값
    private static final double PERCENT_MAX = 100;
    private static final double LIGHT_MAX = 100;
    private static final double PM10_MAX = 100;
    private static final double PM25_MAX = 50;

    private static final double FULL_MOON_AGE = 14.77;      // 보름달 월령

    // 비 올 확률이 높으면 다른 조건이 좋아도 총점을 제한
    private static final int RAIN_LIMIT = 60;
    private static final int RAIN_MAX_SCORE = 20;

    private ObservationIndexCalculator() {
    }

    // 구름량, 강수확률, 광공해 중 하나라도 없으면 계산하지 않음
    // 월령, 습도, 미세먼지는 없으면 그 항목을 빼고 남은 배점을 100점으로 환산
    public static OptionalInt calculate(WeatherInfoEntity weather, BigDecimal lightValue) {
        if (weather.getCloudCover() == null || weather.getPrecipitationProb() == null || lightValue == null) {
            return OptionalInt.empty();
        }

        double score = CLOUD_POINT * lowerIsBetter(weather.getCloudCover(), PERCENT_MAX)
                + RAIN_POINT * lowerIsBetter(weather.getPrecipitationProb(), PERCENT_MAX)
                + LIGHT_POINT * lowerIsBetter(lightValue.doubleValue(), LIGHT_MAX);
        int totalPoint = CLOUD_POINT + RAIN_POINT + LIGHT_POINT;

        if (weather.getMoonAge() != null) {
            score += MOON_POINT * moonRatio(weather.getMoonAge().doubleValue());
            totalPoint += MOON_POINT;
        }
        if (weather.getHumidity() != null) {
            score += HUMIDITY_POINT * lowerIsBetter(weather.getHumidity(), PERCENT_MAX);
            totalPoint += HUMIDITY_POINT;
        }
        if (weather.getPm10() != null) {
            score += PM10_POINT * lowerIsBetter(weather.getPm10(), PM10_MAX);
            totalPoint += PM10_POINT;
        }
        if (weather.getPm25() != null) {
            score += PM25_POINT * lowerIsBetter(weather.getPm25(), PM25_MAX);
            totalPoint += PM25_POINT;
        }

        int result = (int) Math.round(score * 100 / totalPoint);
        if (weather.getPrecipitationProb() >= RAIN_LIMIT) {
            result = Math.min(result, RAIN_MAX_SCORE);
        }
        return OptionalInt.of(result);
    }

    // 값이 0이면 1, 최댓값 이상이면 0
    private static double lowerIsBetter(double value, double max) {
        return clamp(1 - value / max);
    }

    // 보름(14.77일)이면 0, 삭(0일, 29.5일)이면 1
    private static double moonRatio(double moonAge) {
        return clamp(Math.abs(moonAge - FULL_MOON_AGE) / FULL_MOON_AGE);
    }

    private static double clamp(double ratio) {
        return Math.max(0, Math.min(1, ratio));
    }
}
