package starsoverme.domain.follow.entity;

import jakarta.persistence.*;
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

    private Long followingId;

    private Long followerId;

    private LocalDateTime followedAt;


    @Builder
    public FollowEntity(Long followerId,
                        Long followingId)
    {
        this.followerId = followerId;
        this.followingId = followingId;
        this.followedAt = LocalDateTime.now();
    }
}
