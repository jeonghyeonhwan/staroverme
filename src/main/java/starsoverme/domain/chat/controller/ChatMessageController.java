package starsoverme.domain.chat.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import starsoverme.domain.chat.dto.ChatMessageResponse;
import starsoverme.domain.chat.dto.ChatMessageSendRequest;
import starsoverme.domain.chat.service.ChatService;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(
            Principal principal,
            @Valid @Payload ChatMessageSendRequest request
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("로그인이 필요합니다");
        }

        Long userId = (Long) ((Authentication) principal).getPrincipal();

        ChatMessageResponse response = chatService.saveChatMessage(userId, request);

        messagingTemplate.convertAndSend(
                "/topic/chat-rooms." + request.chatRoomId(),
                response
        );
    }
}
