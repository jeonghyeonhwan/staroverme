package starsoverme.domain.spot.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "observation_spot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ObservationSpotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "spot_id")
    private Long spotId;
    @Column(name = "region_id", nullable = false)
    private Long regionId;
    @Column(name = "spot_name", nullable = false, length = 100)
    private String spotName;
    @Column(length = 255)
    private String address;
    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;
    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    @Column(nullable = false, length = 20)
    private String source;
    @Column(name = "tour_content_id", length = 50, unique = true)
    private String tourContentId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public ObservationSpotEntity(Long regionId, String spotName, String address,
                                 BigDecimal latitude, BigDecimal longitude,
                                 String description, String imageUrl,
                                 String source, String tourContentId) {
        this.regionId = regionId;
        this.spotName = spotName;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.imageUrl = imageUrl;
        this.source = source;
        this.tourContentId = tourContentId;
        this.createdAt = LocalDateTime.now();
    }
}
