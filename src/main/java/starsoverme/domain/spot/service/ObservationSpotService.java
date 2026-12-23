package starsoverme.domain.spot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.spot.client.TourApiClient;
import starsoverme.domain.spot.converter.ObservationSpotConverter;
import starsoverme.domain.spot.dto.ObservationSpotResponse;
import starsoverme.domain.spot.entity.ObservationSpotEntity;
import starsoverme.domain.spot.repository.ObservationSpotRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObservationSpotService {

    private final ObservationSpotRepository observationSpotRepository;
    private final TourApiClient tourApiClient;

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
        List<String> keywords = List.of("천문대", "은하수", "별빛");
        int savedCount = 0;

        for (String keyword : keywords) {
            for (Map<String, Object> item : tourApiClient.searchKeyword(keyword)) {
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
                        .spotName(String.valueOf(item.get("title")))
                        .address(address)
                        .latitude(new BigDecimal(String.valueOf(item.get("mapy"))))
                        .longitude(new BigDecimal(String.valueOf(item.get("mapx"))))
                        .description(null)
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
        if (address.contains("강릉")) return 3L;
        if (address.contains("안동")) return 4L;
        if (address.startsWith("대전")) return 5L;
        if (address.contains("청주")) return 6L;
        if (address.contains("전주")) return 7L;
        if (address.startsWith("대구")) return 8L;
        if (address.startsWith("부산")) return 9L;
        if (address.startsWith("제주")) return 10L;
        return null;
    }
}