package starsoverme.domain.map.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "personal_map")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PersonalMapEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mapId;

    @Column(nullable = false, updatable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MapVisibility visibility;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PersonalMapEntity(Long userId, MapVisibility visibility) {
        this.userId = userId;
        this.visibility = visibility;
        this.createdAt = LocalDateTime.now();
    }

    public void changeVisibility(MapVisibility visibility) {
        this.visibility = visibility;
        this.updatedAt = LocalDateTime.now();
    }
}
