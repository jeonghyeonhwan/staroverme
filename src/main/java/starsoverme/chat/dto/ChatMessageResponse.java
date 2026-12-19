package starsoverme.chat.dto;

import java.time.LocalDateTime;

public record ChatMessageResponse(
        Long chatMessageId,
        Long senderId,
        String content,
        boolean read,
        LocalDateTime sentAt
) {
}
