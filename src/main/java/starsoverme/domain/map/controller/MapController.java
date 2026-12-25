package starsoverme.domain.map.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import starsoverme.domain.map.dto.ArchiveVisibility;
import starsoverme.domain.map.dto.MapConfigResponse;
import starsoverme.domain.map.dto.MapPhotoMarkerResponse;
import starsoverme.domain.map.dto.MapPostMarkerResponse;
import starsoverme.domain.map.dto.MapRegionResponse;
import starsoverme.domain.map.dto.MapVisibilityRequest;
import starsoverme.domain.map.service.MapService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;
import starsoverme.exceptions.ErrorResponse;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/map")
public class MapController {

    private final MapService mapService;

    @Value("${kakao.javascript-key}")
    private String kakaoJavascriptKey;

    private Long requireLogin(Long userId) {
        if (userId == null) throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        return userId;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> invalidVisibility() {
        return mapError(ErrorCode.INVALID_MAP_VISIBILITY);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> invalidParameter() {
        return mapError(ErrorCode.INVALID_MAP_PARAMETER);
    }

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ResponseEntity<ErrorResponse> mapDataError(RuntimeException exception) {
        log.error("지도 데이터 처리 실패", exception);
        return mapError(ErrorCode.MAP_DATA_ERROR);
    }

    private ResponseEntity<ErrorResponse> mapError(ErrorCode error) {
        return ResponseEntity.status(error.getStatus()).body(new ErrorResponse(error.getCode(), error.getMessage()));
    }

    @GetMapping("/archive/visibility")
    public ArchiveVisibility getVisibility(@AuthenticationPrincipal Long userId) {
        return new ArchiveVisibility(mapService.getArchiveVisibility(requireLogin(userId)));
    }

    @PatchMapping("/archive/visibility")
    public ResponseEntity<Void> changeVisibility(@AuthenticationPrincipal Long userId,
                                                 @RequestBody ArchiveVisibility request) {
        mapService.changeArchiveVisibility(requireLogin(userId), request.visibility());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/archives/{ownerId}")
    public List<MapPhotoMarkerResponse> getSharedPhotos(@AuthenticationPrincipal Long userId,
                                                        @PathVariable Long ownerId) {
        return mapService.getSharedPhotos(requireLogin(userId), ownerId);
    }

    @GetMapping("/archive")
    public ResponseEntity<List<MapPhotoMarkerResponse>> getArchivePhotos(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(mapService.getArchivePhotos(requireLogin(userId)));
    }

    @PatchMapping("/archive/photos/{photoId}/visibility")
    public ResponseEntity<Void> updateMapVisibility(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long photoId,
            @Valid @RequestBody MapVisibilityRequest request
    ) {
        if (!mapService.updateMapVisibility(requireLogin(userId), photoId, request.mapVisible())) {
            throw new BusinessException(ErrorCode.NOT_FOUND_MAP_PHOTO);
        }
        return ResponseEntity.noContent().build();
    }

    // 카카오 지도 설정 조회
    @GetMapping("/config")
    public ResponseEntity<MapConfigResponse> getMapConfig() {
        if (kakaoJavascriptKey.isBlank()) throw new BusinessException(ErrorCode.MAP_CONFIG_MISSING);
        return ResponseEntity.ok(new MapConfigResponse(kakaoJavascriptKey));
    }

    // 지도 지역별 대표 좌표 조회
    @GetMapping("/regions")
    public ResponseEntity<List<MapRegionResponse>> getRegions() {
        return ResponseEntity.ok(mapService.getRegions());
    }

    // 메인 지도 인기 사진 마커 조회
    @GetMapping("/markers")
    public ResponseEntity<List<MapPostMarkerResponse>> getMapMarkers(
            @RequestParam(required = false) Long regionId
    ) {
        return ResponseEntity.ok(mapService.getPopularMarkers(regionId));
    }
}
