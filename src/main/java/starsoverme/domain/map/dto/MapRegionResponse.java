package starsoverme.domain.map.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class MapRegionResponse {
    private Long regionId;
    private String regionName;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
