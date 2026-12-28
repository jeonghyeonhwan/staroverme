package starsoverme.domain.astro.entity;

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
@Table(name = "astro_event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AstroEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    // 천문현상명
    @Column(nullable = false, length = 100)
    private String eventName;

    // 발생 일시 (월 요약은 그 달 1일 0시)
    @Column(nullable = false)
    private LocalDateTime occurredAt;

    // 설명
    @Column(length = 500)
    private String description;

    // 월 요약 여부
    @Column(name = "is_monthly", nullable = false)
    private boolean monthly;

    // 수집한 시각
    @Column(nullable = false)
    private LocalDateTime collectedAt;

    @Builder
    public AstroEventEntity(
            String eventName,
            LocalDateTime occurredAt,
            String description,
            boolean monthly
    ) {
        this.eventName = eventName;
        this.occurredAt = occurredAt;
        this.description = description;
        this.monthly = monthly;
        this.collectedAt = LocalDateTime.now();
    }
}
