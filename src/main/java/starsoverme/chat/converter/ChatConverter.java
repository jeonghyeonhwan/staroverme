package starsoverme.chat.converter;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import starsoverme.chat.dto.ChatMessageResponse;
import starsoverme.chat.entity.ChatMessage;

@Component
@RequiredArgsConstructor
public class ChatConverter {

    public ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage) {
        return ChatMessageResponse.builder()
                .chatMessageId(chatMessage.getId())
                .senderId(chatMessage.getSenderId())
                .content(chatMessage.getContent())
                .read(chatMessage.isRead())
                .sentAt(chatMessage.getSentAt())
                .build();
    }
}
