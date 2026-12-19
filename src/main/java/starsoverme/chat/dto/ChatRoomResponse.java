package starsoverme.chat.dto;

import java.time.LocalDateTime;

public record ChatRoomResponse(
        Long chatRoomId,
        Long targetUserId,
        LocalDateTime lastMessageAt
) {
}
