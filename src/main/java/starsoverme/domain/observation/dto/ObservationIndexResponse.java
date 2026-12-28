package starsoverme.domain.observation.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ObservationIndexResponse {

    private Long regionId;
    private LocalDateTime targetAt;
    private Integer score;      // 관측지수 (0~100)
}
