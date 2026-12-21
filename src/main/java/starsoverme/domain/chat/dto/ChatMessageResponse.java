package starsoverme.domain.chat.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ChatMessageResponse(
        Long chatMessageId,
        Long senderId,
        String content,
        boolean read,
        LocalDateTime sentAt
) {
}
