package starsoverme.domain.chat.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.chat.converter.ChatConverter;
import starsoverme.domain.chat.dto.ChatMessageResponse;
import starsoverme.domain.chat.dto.ChatMessageSendRequest;
import starsoverme.domain.chat.dto.ChatRoomCreateRequest;
import starsoverme.domain.chat.dto.ChatRoomResponse;
import starsoverme.domain.chat.entity.ChatMessage;
import starsoverme.domain.chat.entity.ChatRoom;
import starsoverme.domain.chat.entity.ChatRoomMember;
import starsoverme.domain.chat.repository.ChatMessageRepository;
import starsoverme.domain.chat.repository.ChatRoomMemberRepository;
import starsoverme.domain.chat.repository.ChatRoomRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatService {

    private final AuthRepository authRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatConverter chatConverter;

    @Transactional
    public ChatRoomResponse createChatRoom(Long userId, ChatRoomCreateRequest request) {
        Long targetUserId = request.targetUserId();
        if (targetUserId == null) {
            throw new IllegalArgumentException("상대방이 없습니다");
        }

        if (targetUserId.equals(userId)) {
            throw new IllegalArgumentException("자기와의 채팅은할 수 없습니다");
        }

        if (!authRepository.existsById(targetUserId)) {
            throw new IllegalArgumentException("상대방 회원이 없습니다");
        }

        for (ChatRoomMember member : chatRoomMemberRepository.findAllByUserId(userId)) {
            Long chatRoomId = member.getChatRoom().getId();
            if (chatRoomMemberRepository.existsByChatRoomIdAndUserId(chatRoomId, targetUserId)) {
                return toChatRoomResponse(member.getChatRoom(), userId, targetUserId);
            }
        }

        ChatRoom chatRoom = chatRoomRepository.save(
                ChatRoom.builder()
                        .createdAt(LocalDateTime.now())
                        .build()
        );
        chatRoomMemberRepository.save(
                ChatRoomMember.builder()
                        .chatRoom(chatRoom)
                        .userId(userId)
                        .build()
        );
        chatRoomMemberRepository.save(
                ChatRoomMember.builder()
                        .chatRoom(chatRoom)
                        .userId(targetUserId)
                        .build()
        );
        return toChatRoomResponse(chatRoom, userId, targetUserId);
    }

    public List<ChatRoomResponse> getChatRoomList(Long userId) {
        List<ChatRoomResponse> chatRoomResponseList = new ArrayList<>();

        for (ChatRoomMember member : chatRoomMemberRepository.findAllByUserId(userId)) {
            ChatRoom chatRoom = member.getChatRoom();

            Long targetUserId = null;
            for (ChatRoomMember roomMember : chatRoomMemberRepository.findAllByChatRoomId(chatRoom.getId())) {
                if (!roomMember.getUserId().equals(userId)) {
                    targetUserId = roomMember.getUserId();
                }
            }

            chatRoomResponseList.add(toChatRoomResponse(chatRoom, userId, targetUserId));
        }

        return chatRoomResponseList;
    }

    @Transactional
    public List<ChatMessageResponse> getChatMessageList(Long userId, Long chatRoomId) {
        if (!chatRoomMemberRepository.existsByChatRoomIdAndUserId(chatRoomId, userId)) {
            throw new IllegalArgumentException("채팅 참여자가 아닙니다");
        }

        List<ChatMessage> chatMessageList =
                chatMessageRepository.findAllByChatRoomIdOrderBySentAtAsc(chatRoomId);

        for (ChatMessage chatMessage : chatMessageList) {
            if (!chatMessage.getSenderId().equals(userId) && !chatMessage.isRead()) {
                chatMessage.markAsRead();
            }
        }

        List<ChatMessageResponse> chatMessageResponseList = new ArrayList<>();
        for (ChatMessage chatMessage : chatMessageList) {
            chatMessageResponseList.add(chatConverter.toChatMessageResponse(chatMessage));
        }

        return chatMessageResponseList;
    }

    @Transactional
    public ChatMessageResponse saveChatMessage(Long userId, ChatMessageSendRequest request) {
        Long chatRoomId = request.chatRoomId();

        if (!chatRoomMemberRepository.existsByChatRoomIdAndUserId(chatRoomId, userId)) {
            throw new IllegalArgumentException("채팅 참여자가 아닙니다");
        }

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 없습니다"));

        LocalDateTime now = LocalDateTime.now();

        ChatMessage chatMessage = chatMessageRepository.save(
                ChatMessage.builder()
                        .chatRoom(chatRoom)
                        .senderId(userId)
                        .content(request.content())
                        .sentAt(now)
                        .build()
        );

        chatRoom.updateLastMessageAt(now);

        return chatConverter.toChatMessageResponse(chatMessage);
    }

    private ChatRoomResponse toChatRoomResponse(
            ChatRoom chatRoom,
            Long userId,
            Long targetUserId
    ) {
        String targetNickname = authRepository.findById(targetUserId)
                .map(AuthEntity::getDisplayNickname)
                .orElse("알수없음");

        String lastMessageContent = chatMessageRepository
                .findTopByChatRoomIdOrderBySentAtDesc(chatRoom.getId())
                .map(ChatMessage::getContent)
                .orElse(null);

        long unreadCount = chatMessageRepository
                .countByChatRoomIdAndSenderIdNotAndReadFalse(chatRoom.getId(), userId);

        return ChatRoomResponse.builder()
                .chatRoomId(chatRoom.getId())
                .targetUserId(targetUserId)
                .targetNickname(targetNickname)
                .lastMessageContent(lastMessageContent)
                .lastMessageAt(chatRoom.getLastMessageAt())
                .unreadCount(unreadCount)
                .build();
    }
}