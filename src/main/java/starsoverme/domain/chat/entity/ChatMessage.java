package starsoverme.domain.chat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_message")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_message_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_room_id", nullable = false)
    private ChatRoom chatRoom;
    @Column(name = "sender_id", nullable = false)
    private Long senderId;
    @Column(name = "content", nullable = false, length = 1000)
    private String content;
    @Column(name = "is_read", nullable = false)
    private boolean read;
    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime sentAt;

    @Builder
    public ChatMessage(
            ChatRoom chatRoom,
            Long senderId,
            String content,
            LocalDateTime sentAt) {
        this.chatRoom = chatRoom;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = sentAt;
        this.read = false;
    }

    public void markAsRead() {
        this.read = true;
    }
}
