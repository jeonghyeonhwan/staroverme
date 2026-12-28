package starsoverme.domain.spot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.post.entity.PostEntity;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;
import starsoverme.domain.post.repository.PostPhotoRepository;
import starsoverme.domain.post.repository.PostRepository;
import starsoverme.domain.spot.client.TourApiClient;
import starsoverme.domain.spot.converter.ObservationSpotConverter;
import starsoverme.domain.spot.dto.NearbyPostResponse;
import starsoverme.domain.spot.dto.ObservationSpotResponse;
import starsoverme.domain.spot.entity.FavoriteSpotEntity;
import starsoverme.domain.spot.entity.ObservationSpotEntity;
import starsoverme.domain.spot.repository.FavoriteSpotRepository;
import starsoverme.domain.spot.repository.ObservationSpotRepository;
import starsoverme.exceptions.ErrorCode;
import starsoverme.exceptions.BusinessException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObservationSpotService {

    private final ObservationSpotRepository observationSpotRepository;
    private final TourApiClient tourApiClient;
    private final PostRepository postRepository;
    private final PostPhotoRepository postPhotoRepository;
    private final AuthRepository authRepository;
    private final FavoriteSpotRepository favoriteSpotRepository;

    public List<ObservationSpotResponse> getObservationSpotList(Long regionId) {
        List<ObservationSpotEntity> spotList = regionId == null
                ? observationSpotRepository.findAll()
                : observationSpotRepository.findAllByRegionId(regionId);

        return spotList.stream()
                .map(ObservationSpotConverter::toObservationSpotResponse)
                .toList();
    }

    @Transactional
    public int collectObservationSpots() {
        List<String> keywords = List.of("천문대", "은하수", "은하", "별빛", "밤하늘", "별자리");
        int savedCount = 0;

        for (String keyword : keywords) {
            for (Map<String, Object> item : tourApiClient.searchKeyword(keyword)) {
                String contentTypeId = String.valueOf(item.get("contenttypeid"));
                if (!contentTypeId.equals("12") && !contentTypeId.equals("14")) {
                    continue;
                }

                String spotName = String.valueOf(item.get("title"));
                if (!spotName.contains(keyword)) {
                    continue;
                }

                if (spotName.contains("교") || spotName.contains("문화")
                        || spotName.contains("문학")) {
                    continue;
                }

                String tourContentId = String.valueOf(item.get("contentid"));

                if (observationSpotRepository.findByTourContentId(tourContentId).isPresent()) {
                    continue;
                }

                String address = String.valueOf(item.getOrDefault("addr1", ""));
                Long regionId = findRegionId(address);

                if (regionId == null) {
                    continue;
                }

                ObservationSpotEntity spot = ObservationSpotEntity.builder()
                        .regionId(regionId)
                        .spotName(spotName)
                        .address(address)
                        .latitude(new BigDecimal(String.valueOf(item.get("mapy"))))
                        .longitude(new BigDecimal(String.valueOf(item.get("mapx"))))
                        .description(tourApiClient.getOverview(tourContentId))
                        .imageUrl(String.valueOf(item.getOrDefault("firstimage", "")))
                        .source("TOUR_API")
                        .tourContentId(tourContentId)
                        .build();

                observationSpotRepository.save(spot);
                savedCount++;
            }
        }

        return savedCount;
    }

    private Long findRegionId(String address) {
        if (address == null) {
            return null;
        }
        if (address.startsWith("서울")) return 1L;
        if (address.contains("춘천")) return 2L;
        if (address.startsWith("강원")) return 3L;
        if (address.startsWith("경상북도") || address.startsWith("경북")) return 4L;
        if (address.startsWith("대전")) return 5L;
        if (address.startsWith("충청북도") || address.startsWith("충북")) return 6L;
        if (address.startsWith("전북") || address.startsWith("전라북도")) return 7L;
        if (address.startsWith("대구")) return 8L;
        if (address.startsWith("부산")) return 9L;
        if (address.startsWith("제주")) return 10L;
        return null;
    }

    public ObservationSpotResponse getObservationSpot(Long spotId) {
        ObservationSpotEntity spot = observationSpotRepository.findById(spotId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_SPOT));

        return ObservationSpotConverter.toObservationSpotResponse(spot);
    }

    public List<NearbyPostResponse> getNearbyPostList(Long spotId) {
        ObservationSpotEntity spot = observationSpotRepository.findById(spotId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_SPOT));

        List<PostEntity> postList = postRepository.findAll().stream()
                .filter(post -> post.getStatus() == PostStatus.NORMAL)
                .filter(post -> post.getVisibility() == PostVisibility.PUBLIC)
                .filter(post -> post.getLatitude() != null && post.getLongitude() != null)
                .sorted(Comparator.comparingDouble(post -> calculateDistanceKm(spot, post)))
                .limit(8)
                .toList();

        List<Long> postIdList = postList.stream()
                .map(PostEntity::getPostId)
                .toList();

        Map<Long, String> thumbnailMap = postPhotoRepository
                .findByPost_PostIdInAndRepresentativeTrue(postIdList)
                .stream()
                .collect(Collectors.toMap(
                        photo -> photo.getPost().getPostId(),
                        PostPhotoEntity::getFilePath,
                        (first, second) -> first
                ));

        return postList.stream()
                .map(post -> new NearbyPostResponse(
                        post.getPostId(),
                        post.getTitle(),
                        thumbnailMap.get(post.getPostId()),
                        calculateDistanceKm(spot, post)
                ))
                .toList();
    }

    private double calculateDistanceKm(ObservationSpotEntity spot, PostEntity post) {
        double earthRadiusKm = 6371.0;
        double latitudeDistance = Math.toRadians(
                post.getLatitude().doubleValue() - spot.getLatitude().doubleValue()
        );
        double longitudeDistance = Math.toRadians(
                post.getLongitude().doubleValue() - spot.getLongitude().doubleValue()
        );

        double a = Math.sin(latitudeDistance / 2) * Math.sin(latitudeDistance / 2)
                + Math.cos(Math.toRadians(spot.getLatitude().doubleValue()))
                * Math.cos(Math.toRadians(post.getLatitude().doubleValue()))
                * Math.sin(longitudeDistance / 2) * Math.sin(longitudeDistance / 2);

        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public List<ObservationSpotResponse> getFavoriteSpots(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));
        if (!"ACTIVE".equals(user.getStatus())
                || (!"PREMIUM".equals(user.getRole()) && !"ADMIN".equals(user.getRole()))) {
            throw new BusinessException(ErrorCode.MAP_SUBSCRIPTION_REQUIRED);
        }
        return favoriteSpotRepository.findFavoriteSpots(userId).stream()
                .map(ObservationSpotConverter::toObservationSpotResponse)
                .toList();
    }

    public boolean isFavorite(Long userId, Long spotId) {
        return userId != null && favoriteSpotRepository.findByUserIdAndSpotId(userId, spotId).isPresent();
    }

    @Transactional
    public boolean updateFavoriteSpot(Long userId, Long spotId, Boolean enabled) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }

        AuthEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_USER));

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_SPOT);
        }

        Optional<FavoriteSpotEntity> favorite =
                favoriteSpotRepository.findByUserIdAndSpotId(userId, spotId);
        // 기존 요청은 토글로 처리하고, 명시한 상태는 중복 요청에도 유지한다.
        boolean register = enabled != null ? enabled : favorite.isEmpty();
        if (!register) {
            favorite.ifPresent(favoriteSpotRepository::delete);
            return false;
        }

        if (!"PREMIUM".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_SPOT);
        }
        if (favorite.isPresent()) {
            return true;
        }
        if (!observationSpotRepository.existsById(spotId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_SPOT);
        }

        favoriteSpotRepository.save(FavoriteSpotEntity.builder()
                .userId(userId)
                .spotId(spotId)
                .alertScore(65)
                .build());
        return true;
    }
}