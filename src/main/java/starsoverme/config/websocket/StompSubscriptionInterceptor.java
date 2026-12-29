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

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class StompSubscriptionInterceptor implements ChannelInterceptor {

    private static final Pattern CHAT_ROOM_DESTINATION =
            Pattern.compile("^/topic/chat-rooms\\.(\\d+)$");

    private final ChatRoomMemberRepository chatRoomMemberRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        String destination = accessor.getDestination();

        if (StompCommand.SEND.equals(accessor.getCommand())
                && destination != null
                && destination.startsWith("/topic/")) {
            throw new IllegalArgumentException("채팅방으로 직접 메시지를 보낼 수 없습니다");
        }

        if (!StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            return message;
        }

        Matcher matcher = destination == null
                ? null
                : CHAT_ROOM_DESTINATION.matcher(destination);

        if (matcher == null || !matcher.matches()) {
            throw new IllegalArgumentException("허용되지 않은 구독 주소입니다");
        }

        Authentication authentication = (Authentication) accessor.getUser();

        if (authentication == null) {
            throw new IllegalArgumentException("로그인이 필요합니다");
        }

        Long chatRoomId = Long.valueOf(matcher.group(1));
        Long userId = (Long) authentication.getPrincipal();

        if (!chatRoomMemberRepository
                .existsByChatRoomIdAndUserId(chatRoomId, userId)) {
            throw new IllegalArgumentException("채팅 참여자가 아닙니다");
        }

        return message;
    }
}