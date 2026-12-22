package starsoverme.domain.light.entity;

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

import java.math.BigDecimal;

// 정현환

@Entity
@Table(name = "light_pollution")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LightPollutionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lightPollutionId;

    private Long regionId;

    // 측정 지점
    private String measurementPoint;

    // 빛공해 값 (VIIRS 야간광 복사휘도, nW/cm²·sr)
    @Column(precision = 10, scale = 3)
    private BigDecimal lightValue;

    @Builder
    public LightPollutionEntity(Long regionId, String measurementPoint, BigDecimal lightValue) {
        this.regionId = regionId;
        this.measurementPoint = measurementPoint;
        this.lightValue = lightValue;
    }

    public void updateLightValue(String measurementPoint, BigDecimal lightValue) {
        this.measurementPoint = measurementPoint;
        this.lightValue = lightValue;
    }
}
