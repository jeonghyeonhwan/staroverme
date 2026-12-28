package starsoverme.domain.astro.vo;
// 작성자 : 박도영, 작성일 : 2026-12-28

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

// 알림을 보낼 천문현상 종류 (종류를 늘리려면 여기에 추가)
@Getter
@RequiredArgsConstructor
public enum AstroAlarmType {
    METEOR_SHOWER("유성우"),
    SOLAR_ECLIPSE("일식"),
    LUNAR_ECLIPSE("월식"),
    ;

    private static final String NOT_OBSERVABLE = "국내 관측 불가";

    private final String keyword;

    // 현상명에 키워드가 있으면 알림 대상 (국내에서 볼 수 없는 현상은 제외)
    public static boolean isAlarmTarget(String eventName) {
        return !eventName.contains(NOT_OBSERVABLE)
                && Arrays.stream(values()).anyMatch(type -> eventName.contains(type.keyword));
    }
}
