package starsoverme.domain.moon.vo;
// 작성자 : 박도영, 작성일 : 2026-12-28

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

// 달의 위상과 기준이 되는 음력 날짜
@Getter
@RequiredArgsConstructor
public enum MoonPhase {
    NEW_MOON("삭", 1),
    WAXING_CRESCENT("초승달", 3),
    FIRST_QUARTER("상현달", 8),
    WAXING_GIBBOUS("차오르는 달", 11),
    FULL_MOON("보름달", 15),
    WANING_GIBBOUS("기우는 달", 19),
    LAST_QUARTER("하현달", 23),
    WANING_CRESCENT("그믐달", 27);

    private static final int LUNAR_MONTH = 30;      // 음력 한 달의 일수

    private final String phaseName;
    private final int lunarDay;

    // 월령을 음력 날짜로 바꿔 가장 가까운 위상 찾기 (차이가 같으면 앞의 위상)
    public static MoonPhase from(BigDecimal moonAge) {
        int today = moonAge.intValue() + 1;     // 월령 0.x일 = 음력 1일

        MoonPhase nearest = NEW_MOON;
        for (MoonPhase phase : values()) {
            if (phase.distanceTo(today) < nearest.distanceTo(today)) {
                nearest = phase;
            }
        }
        return nearest;
    }

    // 기준 날짜와의 차이 (월말은 다음 달 1일과도 비교)
    private int distanceTo(int day) {
        int distance = Math.abs(day - lunarDay);
        return Math.min(distance, LUNAR_MONTH - distance);
    }
}
