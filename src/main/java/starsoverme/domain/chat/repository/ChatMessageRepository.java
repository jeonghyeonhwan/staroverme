package starsoverme.domain.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.chat.entity.ChatMessage;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findAllByChatRoomIdOrderBySentAtAsc(Long chatRoomId);
}
