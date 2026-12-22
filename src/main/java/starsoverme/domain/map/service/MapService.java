package starsoverme.domain.map.service;

import org.springframework.stereotype.Service;
import starsoverme.domain.map.dto.MapPhotoMarkerResponse;

import java.util.List;

@Service
public class MapService {

    public List<MapPhotoMarkerResponse> findAll(){
        // 황매산 임시데이터
        MapPhotoMarkerResponse photo1 = MapPhotoMarkerResponse.builder()
                .postId(1L)
                .title("경상남도 합천 황매산")
                .imageUrl("/images/황매산.jpg")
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
                .imageUrl("/images/함백산.jpg")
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
                .imageUrl("/images/벗고개.jpg")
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
