package starsoverme.domain.map.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.map.dto.MapConfigResponse;
import starsoverme.domain.map.dto.MapPhotoMarkerResponse;
import starsoverme.domain.map.service.MapService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/map")
public class MapController {

    private final MapService mapService;

    @Value("${kakao.javascript-key}")
    private String kakaoJavascriptKey;

    // 카카오 지도 설정 조회
    @GetMapping("/config")
    public ResponseEntity<MapConfigResponse> getMapConfig() {
        return ResponseEntity.ok(new MapConfigResponse(kakaoJavascriptKey));
    }

    // 지도 사진 마커 조회
    @GetMapping("/markers")
    public ResponseEntity<List<MapPhotoMarkerResponse>> getMapMarkers() {
        return ResponseEntity.ok(mapService.findAll());
    }

}
