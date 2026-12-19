package starsoverme.chat.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import starsoverme.chat.dto.ChatMessageResponse;
import starsoverme.chat.entity.ChatMessage;

@Component
@RequiredArgsConstructor
public class ChatConverter {

    public ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage) {
        return new ChatMessageResponse(
                chatMessage.getId(),
                chatMessage.getSenderId(),
                chatMessage.getContent(),
                chatMessage.isRead(),
                chatMessage.getSentAt()
        );
    }
}
