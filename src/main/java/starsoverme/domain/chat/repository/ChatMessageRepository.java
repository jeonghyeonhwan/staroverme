package starsoverme.domain.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.chat.entity.ChatMessage;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findAllByChatRoomIdOrderBySentAtAsc(Long chatRoomId);
    Optional<ChatMessage> findTopByChatRoomIdOrderBySentAtDesc(Long chatRoomId);
    long countByChatRoomIdAndSenderIdNotAndReadFalse(Long chatRoomId, Long senderId);
}