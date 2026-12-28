package starsoverme.domain.map.dto;

import jakarta.validation.constraints.NotNull;

public record MapVisibilityRequest(
        @NotNull(message = "지도 표시 여부를 선택하세요.") Boolean mapVisible
) {
}
