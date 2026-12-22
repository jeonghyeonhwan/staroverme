package starsoverme.domain.chat.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ChatRoomResponse(
        Long chatRoomId,
        Long targetUserId,
        String targetNickname,
        String lastMessageContent,
        LocalDateTime lastMessageAt,
        long unreadCount
) {
}