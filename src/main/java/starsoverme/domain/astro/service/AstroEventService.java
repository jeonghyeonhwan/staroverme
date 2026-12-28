package starsoverme.domain.astro.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import starsoverme.common.event.NotificationCreatedEvent;
import starsoverme.domain.astro.client.AstroEventClient;
import starsoverme.domain.astro.dto.AstroEventResponse;
import starsoverme.domain.astro.entity.AstroEventEntity;
import starsoverme.domain.astro.repository.AstroEventRepository;
import starsoverme.domain.astro.vo.AstroAlarmType;
import starsoverme.domain.auth.service.AuthService;
import starsoverme.domain.notification.type.NotificationType;
import starsoverme.exceptions.BusinessException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AstroEventService {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter ALARM_DATE_FORMATTER = DateTimeFormatter.ofPattern("(M월 d일) ");
    private static final DateTimeFormatter DAILY_DATE_FORMATTER = DateTimeFormatter.ofPattern("M월 d일");
    private static final int UPCOMING_DAYS = 30;            // 일별 현상을 며칠 뒤까지 찾을지
    private static final int COLLECT_MONTHS = 24;           // 올해 1월부터 내년 12월까지
    private static final int MONTH_LENGTH = 6;              // 월 요약의 locdate 길이 (202612)
    private static final int EVENT_NAME_LENGTH = 100;
    private static final int DESCRIPTION_LENGTH = 500;

    private final AstroEventClient astroEventClient;
    private final AstroEventRepository astroEventRepository;
    private final AuthService authService;
    private final ApplicationEventPublisher publisher;

    // 올해와 내년 천문현상 저장 (이미 값이 있는 달은 API 호출 안 함)
    public void collectAstroEvent() {
        YearMonth startMonth = YearMonth.of(LocalDate.now(KOREA).getYear(), 1);

        for (int i = 0; i < COLLECT_MONTHS; i++) {
            collectMonth(startMonth.plusMonths(i));
        }
    }

    // 이번 달 천문현상 (제목과 설명)
    public Optional<AstroEventEntity> findMonthlyEvent() {
        return astroEventRepository
                .findFirstByMonthlyTrueAndOccurredAt(LocalDate.now(KOREA).withDayOfMonth(1).atStartOfDay());
    }

    // 오늘 천문현상, 없으면 가장 가까운 예정 현상 (예 : "오늘 망", "1월 3일 지구 근일점" / 같은 날 여러 개면 모두 표시)
    public Optional<String> findDailyEventText() {
        LocalDate today = LocalDate.now(KOREA);
        List<AstroEventEntity> eventList = astroEventRepository
                .findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
                        today.atStartOfDay(), today.plusDays(UPCOMING_DAYS + 1).atStartOfDay());
        if (eventList.isEmpty()) {
            return Optional.empty();
        }

        LocalDate eventDate = eventList.get(0).getOccurredAt().toLocalDate();
        String dateText = eventDate.equals(today) ? "오늘" : eventDate.format(DAILY_DATE_FORMATTER);

        return Optional.of(eventList.stream()
                .filter(event -> event.getOccurredAt().toLocalDate().equals(eventDate))
                .map(event -> event.getEventName().replaceAll("\\(ZHR.*", "").trim())
                .collect(Collectors.joining(" · ", dateText + " ", "")));
    }

    // 7일 뒤, 1일 뒤 천문현상 알림
    public void sendAlarm() {
        sendAlarm(7, NotificationType.ASTRO_WEEK_BEFORE);
        sendAlarm(1, NotificationType.ASTRO_DAY_BEFORE);
    }

    // daysBefore 일 뒤의 천문현상을 유료 회원에게 알림 (수신 설정은 알림 쪽에서 확인)
    public void sendAlarm(int daysBefore, NotificationType type) {
        List<AstroEventEntity> eventList = findAlarmEventList(daysBefore);
        if (eventList.isEmpty()) {
            return;
        }

        List<Long> userIdList = authService.findPremiumUserIdList();
        for (AstroEventEntity event : eventList) {
            for (Long userId : userIdList) {
                publishNotification(userId, event.getEventId(), type);
            }
            log.info("[천문현상 알림] {}일 전 : {}, 대상 {}명", daysBefore, event.getEventName(), userIdList.size());
        }
    }

    // 알림 문구에 넣을 날짜와 현상명 조회 (예 : "(1월 4일) 사분의자리 유성우 극대")
    public Map<Long, String> getAlarmLabelMap(List<Long> eventIdList) {
        return astroEventRepository.findAllById(eventIdList).stream()
                .collect(Collectors.toMap(AstroEventEntity::getEventId, this::toAlarmLabel));
    }

    // 현상명 뒤의 "(ZHR=80) (IMO 기준)" 같은 부가 설명은 제외
    private String toAlarmLabel(AstroEventEntity event) {
        return event.getOccurredAt().format(ALARM_DATE_FORMATTER)
                + event.getEventName().replaceAll("\\(.*", "").trim();
    }

    // 한 명이 실패해도 나머지는 계속 보내도록 기록만 남김
    private void publishNotification(Long userId, Long eventId, NotificationType type) {
        try {
            publisher.publishEvent(NotificationCreatedEvent.builder()
                    .receiverId(userId)
                    .targetId(eventId)
                    .type(type)
                    .build());
        } catch (Exception e) {
            log.error("[천문현상 알림] 요청 실패 : userId={}, eventId={}", userId, eventId, e);
        }
    }

    // 오늘부터 daysBefore 일 뒤에 일어나는 천문현상 중 알림을 보낼 것만 조회
    private List<AstroEventEntity> findAlarmEventList(int daysBefore) {
        LocalDate targetDate = LocalDate.now(KOREA).plusDays(daysBefore);

        return astroEventRepository
                .findByMonthlyFalseAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
                        targetDate.atStartOfDay(), targetDate.plusDays(1).atStartOfDay())
                .stream()
                .filter(event -> AstroAlarmType.isAlarmTarget(event.getEventName()))
                .toList();
    }

    // 한 달치 천문현상 저장
    private void collectMonth(YearMonth month) {
        // 1. 이미 저장된 달이면 넘어가기
        if (astroEventRepository.existsByOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay())) {
            return;
        }

        try {
            // 2. API로 가져오기 (1회 호출)
            List<AstroEventEntity> eventList = astroEventClient.getAstroEventList(month).stream()
                    .map(this::toEntity)
                    .toList();
            if (eventList.isEmpty()) {
                log.info("[천문현상 수집] {} : 아직 공개된 데이터 없음", month);
                return;
            }

            // 3. 한 달치를 한 번에 저장 (중간에 실패하면 그 달은 모두 취소)
            astroEventRepository.saveAll(eventList);
            log.info("[천문현상 수집] {} : {}건", month, eventList.size());
        } catch (BusinessException e) {
            // 한 달이 실패해도 나머지는 계속 (다음 수집 때 다시 시도)
            log.error("[천문현상 수집] {} 실패", month);
        }
    }

    private AstroEventEntity toEntity(AstroEventResponse.Item item) {
        String locdate = item.locdate().trim();
        String event = clean(item.astroEvent());

        // 1. 월 요약 : 날짜가 없어서 그 달 1일 0시로 저장
        if (locdate.length() == MONTH_LENGTH) {
            return AstroEventEntity.builder()
                    .eventName(cut(clean(item.astroTitle()), EVENT_NAME_LENGTH))
                    .occurredAt(LocalDate.parse(locdate + "01", DateTimeFormatter.BASIC_ISO_DATE).atStartOfDay())
                    .description(cut(event, DESCRIPTION_LENGTH))
                    .monthly(true)
                    .build();
        }

        // 2. 일별 현상 : 이름이 길어서 잘리면 전문은 설명에 저장
        return AstroEventEntity.builder()
                .eventName(cut(event, EVENT_NAME_LENGTH))
                .occurredAt(LocalDate.parse(locdate, DateTimeFormatter.BASIC_ISO_DATE)
                        .atTime(toLocalTime(item.astroTime())))
                .description(event.length() > EVENT_NAME_LENGTH ? cut(event, DESCRIPTION_LENGTH) : null)
                .monthly(false)
                .build();
    }

    // "05:30", "3:00" 을 시각으로 변환 (시각이 없는 현상은 0시)
    private LocalTime toLocalTime(String value) {
        if (value == null || !value.trim().matches("([01]?\\d|2[0-3]):[0-5]\\d")) {
            return LocalTime.MIDNIGHT;
        }
        return LocalTime.parse(value.trim(), TIME_FORMATTER);
    }

    // 단어 중간에 들어 있는 줄바꿈 제거
    private String clean(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", "").trim();
    }

    private String cut(String value, int maxLength) {
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
