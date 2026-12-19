package starsoverme.domain.notification.type;

public enum NotificationType {
    COMMENT("%s님이 댓글을 남겼습니다."),
    LIKE("%s님이 회원님의 글을 좋아합니다."),
    FOLLOW("%s님이 회원님을 팔로우합니다.");

    private final String messageFormat;

    NotificationType(String messageFormat) {
        this.messageFormat = messageFormat;
    }

    public String toMessage(String senderName) {
        return String.format(messageFormat, senderName);
    }
}
