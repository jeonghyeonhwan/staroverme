package starsoverme.domain.chat.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import starsoverme.domain.chat.dto.ChatMessageResponse;
import starsoverme.domain.chat.dto.ChatMessageSendRequest;
import starsoverme.domain.chat.service.ChatService;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @AuthenticationPrincipal Long userID,
            @Valid @Payload ChatMessageSendRequest request
    ) {
        if (userID == null) {
            throw new IllegalArgumentException("로그인이 필요합니다");
        }

        ChatMessageResponse response = chatService.saveChatMessage(userID, request);

        messagingTemplate.convertAndSend(
                "topic/chat-rooms" + request.chatRoomId(),
                response
        );
    }
}
