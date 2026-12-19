package starsoverme.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.chat.entity.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
}
