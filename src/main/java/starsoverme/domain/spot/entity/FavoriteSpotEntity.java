package starsoverme.domain.spot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_spot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FavoriteSpotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long favoriteId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "spot_id", nullable = false)
    private Long spotId;

    @Column(name = "alert_score", nullable = false)
    private int alertScore;

    @Column(name = "last_alerted_at")
    private LocalDateTime lastAlertedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private FavoriteSpotEntity(Long userId,
                               Long spotId,
                               int alertScore
    ) {
        this.userId = userId;
        this.spotId = spotId;
        this.alertScore = alertScore;
        this.createdAt = LocalDateTime.now();
    }

    public void markAlerted(LocalDateTime alertedAt) {
        this.lastAlertedAt = alertedAt;
    }
}