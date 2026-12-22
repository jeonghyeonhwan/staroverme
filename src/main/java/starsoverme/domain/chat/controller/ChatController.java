package starsoverme.domain.chat.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.chat.dto.ChatMessageResponse;
import starsoverme.domain.chat.dto.ChatRoomCreateRequest;
import starsoverme.domain.chat.dto.ChatRoomResponse;
import starsoverme.domain.chat.service.ChatService;

import java.util.List;

@RestController
@RequestMapping("/api/chat-rooms")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatRoomResponse> createChatRoom(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ChatRoomCreateRequest request
    ) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ChatRoomResponse response = chatService.createChatRoom(userId, request);
        return  ResponseEntity.ok(response);

    }

    @GetMapping
    public ResponseEntity<List<ChatRoomResponse>> getChatRoomList(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId
    ) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<ChatRoomResponse> responses = chatService.getChatRoomList(userId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{chatRoomId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getChatMessageList(
            @Parameter(hidden = true) @AuthenticationPrincipal Long userId,
            @PathVariable Long chatRoomId
    ) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();


        }

        List<ChatMessageResponse> responses =
                chatService.getChatMessageList(userId, chatRoomId);
        return ResponseEntity.ok(responses);
    }
}
