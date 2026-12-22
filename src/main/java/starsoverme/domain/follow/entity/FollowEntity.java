package starsoverme.domain.follow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table(name = "follow")
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FollowEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "follow_id")
    private Long followId;

    // 팔로우를 누른 사람
    private Long fromUserId;

    // 팔로우를 당한 사람
    private Long toUserId;

    private LocalDateTime followedAt;


    @Builder
    public FollowEntity(Long fromUserId,
                        Long toUserId)
    {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.followedAt = LocalDateTime.now();
    }
}
