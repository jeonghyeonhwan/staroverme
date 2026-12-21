package starsoverme.domain.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessageSendRequest(
        Long chatRoomId,

        @NotBlank
        @Size(max = 1000)
        String content
) {
}
