package starsoverme.domain.chat.converter;

import org.springframework.stereotype.Component;
import starsoverme.domain.chat.dto.ChatMessageResponse;
import starsoverme.domain.chat.entity.ChatMessage;

@Component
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
