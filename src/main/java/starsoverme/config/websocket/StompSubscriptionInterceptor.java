package starsoverme.config.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import starsoverme.domain.chat.repository.ChatRoomMemberRepository;

@Component
@RequiredArgsConstructor
public class StompSubscriptionInterceptor implements ChannelInterceptor {

    private final ChatRoomMemberRepository chatRoomMemberRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();

            if (destination != null && destination.startsWith("/topic/chat-rooms.")) {
                Long chatRoomId = Long.valueOf(
                        destination.substring("/topic/chat-rooms.".length())
                );

                Authentication authentication =
                        (Authentication) accessor.getUser();

                if (authentication == null) {
                    throw new IllegalArgumentException("로그인이 필요합니다");
                }

                Long userId = (Long) authentication.getPrincipal();

                if (!chatRoomMemberRepository
                        .existsByChatRoomIdAndUserId(chatRoomId, userId)) {
                    throw new IllegalArgumentException("채팅 참여자가 아닙니다");
                }
            }
        }
        return message;
    }
}
