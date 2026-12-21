package starsoverme.domain.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.chat.entity.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
}
