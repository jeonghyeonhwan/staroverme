package starsoverme.domain.notification.type;

public enum NotificationType {
    COMMENT("%s님이 댓글을 남겼습니다."),
    LIKE("%s님이 회원님의 글을 좋아합니다."),
    FOLLOW("%s님이 회원님을 팔로우합니다."),

    // 시스템 알림
    SUBSCRIPTION("구독 상태가 변경되었습니다."),
    SUBSCRIPTION_START("구독이 시작되었습니다."),
    SUBSCRIPTION_CANCELED("구독이 해지되었습니다."),
    SUBSCRIPTION_RENEW_SOON("3일 뒤 구독이 자동 결제될 예정입니다."),
    SUBSCRIPTION_EXPIRE_SOON("3일 뒤 구독이 만료됩니다."),
    SUBSCRIPTION_EXPIRED("구독이 만료되었습니다."),
    SPOT("관심 관측지에 새로운 소식이 있습니다."),
    ASTRO("새로운 천문현상 소식이 있습니다."),
    // %s 에 "(1월 4일) 사분의자리 유성우 극대" 처럼 날짜와 현상명이 들어감
    ASTRO_WEEK_BEFORE("7일 뒤%s 현상이 있습니다."),
    ASTRO_DAY_BEFORE("내일%s 현상이 있습니다."),
    // %s 에 줄바꿈 + "처리 상세내용 : 관리자 안내 메시지" 가 들어감 (게시글 삭제 처리 시에만 발행)
    REPORT("[server] 신고된 게시글이 삭제되었습니다.%s");

    private final String messageFormat;

    NotificationType(String messageFormat) {
        this.messageFormat = messageFormat;
    }

    public String toMessage(String senderName) {
        return String.format(messageFormat, senderName);
    }
}
