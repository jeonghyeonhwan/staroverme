package starsoverme.chat.dto;

public record ChatMessageSendRequest(
        Long chatRoomId,
        String content
) {
}
