package starsoverme.domain.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.chat.entity.ChatRoomMember;

import java.util.List;

public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, Long> {

    List<ChatRoomMember> findAllByUserId(Long userId);
    List<ChatRoomMember> findAllByChatRoomId(Long chatRoomId);

    boolean existsByChatRoomIdAndUserId(Long chatRoomId, Long userId);
}
