package starsoverme.domain.map.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.map.converter.MapConverter;
import starsoverme.domain.map.dto.MapPhotoMarkerResponse;
import starsoverme.domain.map.dto.MapPostMarkerResponse;
import starsoverme.domain.map.dto.MapRegionResponse;
import starsoverme.domain.map.repository.MapRepository;
import starsoverme.domain.post.entity.PostPhotoEntity;
import starsoverme.domain.post.entity.PostStatus;
import starsoverme.domain.post.entity.PostVisibility;
import starsoverme.domain.region.repository.RegionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MapService {

    private static final int MARKER_SIZE = 12;
    private final MapRepository mapRepository;
    private final RegionRepository regionRepository;

    // 지역 필터와 지도 이동에 사용할 대표 좌표
    @Transactional(readOnly = true)
    public List<MapRegionResponse> getRegions() {
        return regionRepository.findAll(Sort.by("regionId")).stream()
                .map(MapConverter::toRegionResponse)
                .toList();
    }

    // 메인 지도 인기 사진 마커 조회
    @Transactional(readOnly = true)
    public List<MapPostMarkerResponse> getPopularMarkers(Long regionId) {

        Pageable pageable = PageRequest.of(0, MARKER_SIZE);

        List<PostPhotoEntity> photoList = mapRepository.findPopularMarkers(
                PostStatus.NORMAL,
                PostVisibility.PUBLIC,
                regionId,
                pageable
        );

        return photoList.stream()
                .map(MapConverter::toMarkerResponse)
                .toList();
    }

    public List<MapPhotoMarkerResponse> findAll(){
        // 황매산 임시데이터
        MapPhotoMarkerResponse photo1 = MapPhotoMarkerResponse.builder()
                .postId(1L)
                .title("경상남도 합천 황매산")
                .imageUrl("/images/post1_main.jpg")
                .location("황매산")
                .shootingTime("22:30")
                .description("밤 하늘 촬영")
                .latitude(35.495)
                .longitude(127.974)
                .postUrl("https://www.travie.com/news/articleView.html?idxno=19887")
                .build();

        // 함백산 사진 데이터
        MapPhotoMarkerResponse photo2 = MapPhotoMarkerResponse.builder()
                .postId(2L)
                .title("강원도 정선군 함백산")
                .imageUrl("/images/post2_main.jpg")
                .location("함백산")
                .shootingTime("23:30")
                .description("밤하늘 촬영")
                .latitude(37.1617)
                .longitude(128.9175)
                .postUrl("https://www.travie.com/news/articleView.html?idxno=19887")
                .build();

        // 벗고개 사진 데이터
        MapPhotoMarkerResponse photo3 = MapPhotoMarkerResponse.builder()
                .postId(3L)
                .title("경기도 양평 벗고개")
                .imageUrl("/images/post3_main.jpg")
                .location("벗고개")
                .shootingTime("00:30")
                .description("밤하늘 촬영")
                .latitude(37.4426)
                .longitude(127.7667)
                .postUrl("https://www.travie.com/news/articleView.html?idxno=19887")
                .build();


        return List.of(photo1,photo2,photo3);
    }
}
