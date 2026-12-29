// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
// 메인 지도
let mainMapInstance;

// 지도에 표시된 사진 마커 및 미리보기 목록
let photoOverlays = [];

// 마지막으로 요청한 지역 조회 번호
let markerRequestId = 0;
let mapRegions = [];
let lastMapLevel;
let mapDragged = false;
let regionTimer;
let mapMoveId = 0;

async function initMap() {
    // 지역 좌표 응답을 기다리는 동안에도 카카오맵 로딩
    const regions = mapRequest('/api/map/regions').catch(error => {
        console.error(mapErrorMessage(error));
        return [];
    });
    await loadKakaoMap();
    createMap();
    const buttons = new Set(Array.from(regionButtons, button => button.dataset.regionId));
    mapRegions = (await regions).filter(region =>
        buttons.has(String(region.regionId)) && region.latitude != null && region.longitude != null
    );
}

function createMap() {

    const container = document.getElementById('mainMap');

    const options = {
        center: new kakao.maps.LatLng(36.5, 128.0),
        level: container.clientHeight < 500 ? 13 : 12
    };

    mainMapInstance = new kakao.maps.Map(container, options);

    mainMapInstance.addControl(
        new kakao.maps.ZoomControl(),
        kakao.maps.ControlPosition.RIGHT
    );

    mainMapInstance.addControl(
        new kakao.maps.MapTypeControl(),
        kakao.maps.ControlPosition.TOPRIGHT
    );

    // 옆 영역이 늦게 채워져 지도 높이가 바뀌면 다시 그려 빈 공간을 없앰 (보던 중심은 유지)
    new ResizeObserver(() => {
        const center = mainMapInstance.getCenter();
        mainMapInstance.relayout();
        mainMapInstance.setCenter(center);
    }).observe(container);

    lastMapLevel = mainMapInstance.getLevel();
    updateMarkerSize();
    kakao.maps.event.addListener(mainMapInstance, 'zoom_changed', updateMarkerSize);
    kakao.maps.event.addListener(mainMapInstance, 'dragstart', () => {
        mapDragged = true;
        cancelPendingMove();
    });
    kakao.maps.event.addListener(mainMapInstance, 'zoom_start', cancelPendingMove);
    kakao.maps.event.addListener(mainMapInstance, 'idle', syncRegionFromMap);

    // 카카오맵 로딩 중 선택한 지역 반영
    const activeButton = document.querySelector('.region-filter button.active');

    loadPhotoMarkers(activeButton?.dataset.regionId || '', true);
}

function updateMarkerSize() {
    setPhotoMarkerSize(mainMapInstance, document.getElementById('mainMap'));
}

function cancelPendingMove() {
    clearTimeout(regionTimer);
    mapMoveId++;
}

// 게시글 등록 시 PostService가 사용하는 위도 보정 거리와 동일한 기준
function nearestRegionId(center) {
    const lat = center.getLat();
    const scale = Math.cos(lat * Math.PI / 180);
    let nearestId = '';
    let minDistance = Infinity;
    for (const region of mapRegions) {
        const distance = Math.hypot(region.latitude - lat, (region.longitude - center.getLng()) * scale);
        if (distance < minDistance) {
            minDistance = distance;
            nearestId = String(region.regionId);
        }
    }
    return nearestId;
}

function syncRegionFromMap() {
    const level = mainMapInstance.getLevel();
    // 버튼으로 범위를 맞추거나 마커 클릭으로 중심만 이동한 경우 제외
    if (!mapDragged && level === lastMapLevel) {
        return;
    }
    mapDragged = false;
    lastMapLevel = level;
    cancelPendingMove();
    regionTimer = setTimeout(() => {
        if (level >= NATIONAL_LEVEL) {
            selectRegion('', false);
        } else if (level <= CITY_LEVEL && mapRegions.length) {
            selectRegion(nearestRegionId(mainMapInstance.getCenter()), false);
        }
    }, 200);
}

function fitPhotoMarkers(regionId, photos) {
    const map = mainMapInstance;
    const region = mapRegions.find(item => String(item.regionId) === regionId);
    if (regionId && photos.length <= 1 && (photos.length || region)) {
        const point = photos[0] || region;
        map.setLevel(CITY_LEVEL);
        map.setCenter(new kakao.maps.LatLng(point.latitude, point.longitude));
    } else if (photos.length || (!regionId && mapRegions.length)) {
        const bounds = new kakao.maps.LatLngBounds();
        const points = regionId ? photos : [...mapRegions, ...photos];
        points.forEach(point => bounds.extend(new kakao.maps.LatLng(point.latitude, point.longitude)));
        // 마커 크기와 우측 지도 컨트롤을 위한 여백
        map.setBounds(bounds, 60, 85, 60, 50);
        if (!regionId) {
            // 전국 지도는 자동으로 맞춘 크기에서 한 단계 확대
            map.setLevel(Math.max(NATIONAL_LEVEL, map.getLevel() - 1));
        } else if (map.getLevel() < 6) {
            map.setLevel(6);
        }
    } else {
        map.setLevel(NATIONAL_LEVEL);
        map.setCenter(new kakao.maps.LatLng(36.5, 128.0));
    }
    lastMapLevel = map.getLevel();
    updateMarkerSize();
}

// 전국은 지역별 인기 사진, 지역 필터는 해당 지역의 전체 사진 조회
async function loadPhotoMarkers(regionId, moveMap) {

    if (!mainMapInstance) {
        return;
    }

    const requestId = ++markerRequestId;
    cancelPendingMove();
    const moveId = mapMoveId;

    // 기존 사진 마커 및 미리보기 제거
    photoOverlays.forEach(overlay => {
        overlay.remove();
    });

    photoOverlays = [];

    let url = '/api/map/markers';

    if (regionId) {
        url += `?regionId=${regionId}`;
    }

    try {
        const photos = await mapRequest(url);

        // 이전 지역의 조회 결과 무시
        if (requestId !== markerRequestId) {
            return;
        }

        // 조회 중 직접 지도를 움직인 경우 현재 위치와 확대 단계 유지
        if (moveMap && moveId === mapMoveId) {
            fitPhotoMarkers(regionId, photos);
        }

        document.getElementById('mapStatus').hidden = true;

        // 사진 마커 생성
        const groups = new Map();
        for (const photo of photos) {
            const key = photo.latitude + ',' + photo.longitude;
            if (!groups.has(key)) groups.set(key, []);
            groups.get(key).push(photo);
        }
        groups.forEach(addMainPhotoMarker);
    } catch (error) {
        if (requestId !== markerRequestId) return;
        const status = document.getElementById('mapStatus');
        status.textContent = mapErrorMessage(error);
        status.hidden = false;
    }
}

function addMainPhotoMarker(photos) {
    const marker = createPhotoMarker(mainMapInstance, photos, (map, position, photo) => {
        cancelPendingMove();
        mapDragged = false;
        renderSelectedPost(photo);
        map.relayout();
        focusPhoto(map, position);
        lastMapLevel = map.getLevel();
        // 사진 클릭으로 지역이 바뀌어도 선택한 게시글 유지
        const regionId = photo.regionId != null ? String(photo.regionId) : nearestRegionId(position);
        if (regionId) {
            const active = document.querySelector('.region-filter button.active');
            if (active?.dataset.regionId === regionId) loadObservation(regionId);
            else selectRegion(regionId, false, true);
        }
    }, renderSelectedPost);
    photoOverlays.push(marker);
}

function showMapError(error) {
    document.getElementById('mainMap').textContent = mapErrorMessage(error);
}

initMap().catch(showMapError);
