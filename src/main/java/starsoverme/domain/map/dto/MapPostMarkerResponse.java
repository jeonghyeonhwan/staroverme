package starsoverme.domain.map.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class MapPostMarkerResponse {

    private Long postId;
    private Long regionId;
    private String title;
    private String writerNickname;
    private String thumbnailUrl;
    private String shootingLocationAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime shootingDate;
    private int likeCount;
    private int viewCount;
}
