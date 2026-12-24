package starsoverme.domain.spot.dto;

public record NearbyPostResponse(
        Long postId,
        String title,
        String thumbnailUrl,
        double distanceKm
) {
}