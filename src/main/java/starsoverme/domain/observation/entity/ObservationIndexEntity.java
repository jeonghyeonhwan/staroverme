package starsoverme.domain.observation.entity;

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
@Table(name = "observation_index")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ObservationIndexEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long indexId;

    @Column(nullable = false)
    private Long regionId;

    // 대상 일시 (한국 시간, 정각)
    @Column(nullable = false)
    private LocalDateTime targetAt;

    // 관측지수 (0~100)
    @Column(nullable = false)
    private Integer score;

    @Builder
    public ObservationIndexEntity(Long regionId,
                                  LocalDateTime targetAt,
                                  Integer score
    ) {
        this.regionId = regionId;
        this.targetAt = targetAt;
        this.score = score;
    }

    public void updateScore(Integer score) {
        this.score = score;
    }
}
