package starsoverme.domain.notification.type;

public enum NotificationType {
    COMMENT("%s님이 댓글을 남겼습니다."),
    LIKE("%s님이 회원님의 글을 좋아합니다."),
    FOLLOW("%s님이 회원님을 팔로우합니다."),

    // 시스템 알림
    SUBSCRIPTION("구독 상태가 변경되었습니다."),
    SPOT("관심 관측지에 새로운 소식이 있습니다."),
    ASTRO("새로운 천문현상 소식이 있습니다."),
    REPORT("신고 처리 결과가 등록되었습니다.");

    private final String messageFormat;

    NotificationType(String messageFormat) {
        this.messageFormat = messageFormat;
    }

    public String toMessage(String senderName) {
        return String.format(messageFormat, senderName);
    }
}
