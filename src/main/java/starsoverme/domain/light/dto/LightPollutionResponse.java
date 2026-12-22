package starsoverme.domain.light.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class LightPollutionResponse {

    private Long regionId;

    private String measurementPoint;

    private BigDecimal lightValue;
}
