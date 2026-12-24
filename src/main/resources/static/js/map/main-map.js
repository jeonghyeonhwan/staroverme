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

const CITY_LEVEL = 8;
const NATIONAL_LEVEL = 12;

async function initMap() {

    // 카카오 JavaScript 키 조회
    const response = await fetch('/api/map/config');

    if (!response.ok) {
        throw new Error('지도 설정을 불러오지 못했습니다.');
    }

    const config = await response.json();

    // 좌표 조회에 실패해도 기본 지도와 수동 필터는 사용할 수 있게 한다.
    try {
        const regions = await fetch('/api/map/regions');
        if (!regions.ok) {
            throw new Error('지역 좌표 조회 실패');
        }
        const buttons = new Set(Array.from(regionButtons, button => button.dataset.regionId));
        mapRegions = (await regions.json()).filter(region =>
            buttons.has(String(region.regionId)) && region.latitude != null && region.longitude != null
        );
    } catch (error) {
        console.error(error);
    }

    // 카카오맵 SDK 동적 로딩
    const script = document.createElement('script');

    script.src =
        `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${config.kakaoJavascriptKey}&autoload=false`;

    script.onload = function () {
        if (!window.kakao?.maps) {
            showMapError();
            return;
        }
        kakao.maps.load(createMap);
    };
    script.onerror = showMapError;

    document.head.appendChild(script);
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

    lastMapLevel = mainMapInstance.getLevel();
    updateMarkerSize();
    kakao.maps.event.addListener(mainMapInstance, 'zoom_changed', updateMarkerSize);
    kakao.maps.event.addListener(mainMapInstance, 'dragstart', () => {
        mapDragged = true;
        cancelPendingMove();
    });
    kakao.maps.event.addListener(mainMapInstance, 'zoom_start', cancelPendingMove);
    kakao.maps.event.addListener(mainMapInstance, 'idle', syncRegionFromMap);

    // SDK 로딩 도중 선택한 지역도 반영한다.
    const activeButton = document.querySelector('.region-filter button.active');

    loadPhotoMarkers(activeButton?.dataset.regionId || '', true);
}

function updateMarkerSize() {
    const level = mainMapInstance.getLevel();
    let size = 70;
    if (level >= 13) {
        size = 36;
    } else if (level >= NATIONAL_LEVEL) {
        size = 44;
    } else if (level > CITY_LEVEL) {
        size = 56;
    }
    document.getElementById('mainMap').style.setProperty('--marker-size', size + 'px');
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
    // 버튼으로 범위를 맞추거나 마커 클릭으로 중심만 옮긴 경우는 제외한다.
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
            // 전국은 기본 자동 맞춤보다 한 단계 더 크게 표시한다.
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

// 지역별 인기 사진 마커 조회
async function loadPhotoMarkers(regionId, moveMap) {

    if (!mainMapInstance) {
        return;
    }

    const requestId = ++markerRequestId;
    cancelPendingMove();
    const moveId = mapMoveId;

    // 기존 사진 마커 및 미리보기 제거
    photoOverlays.forEach(overlay => {
        overlay.setMap(null);
    });

    photoOverlays = [];

    let url = '/api/map/markers';

    if (regionId) {
        url += `?regionId=${regionId}`;
    }

    try {
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error('사진 목록을 불러오지 못했습니다.');
        }

        const photos = await response.json();

        // 이전 지역의 조회 결과 무시
        if (requestId !== markerRequestId) {
            return;
        }

        // 자동 필터링이나 응답 대기 중 사용자가 직접 이동한 경우 시점을 유지한다.
        if (moveMap && moveId === mapMoveId) {
            fitPhotoMarkers(regionId, photos);
        }

        // 사진 마커 생성
        photos.forEach(photo => createPhotoMarker(mainMapInstance, photo));
    } catch (error) {
        console.error('사진 마커 조회 실패', error);
    }
}

function createPhotoMarker(map, photo) {
    const position = new kakao.maps.LatLng(photo.latitude, photo.longitude);

    const marker = document.createElement('button');
    marker.type = 'button';
    marker.className = 'photo-marker';
    marker.setAttribute('aria-label', photo.title);
    const thumbnail = document.createElement('img');
    thumbnail.alt = '';
    // 업로드 파일이 없는 경우에도 마커 위치와 클릭 영역을 유지한다.
    thumbnail.onerror = () => {
        marker.textContent = '★';
    };
    thumbnail.src = photo.thumbnailUrl;
    marker.appendChild(thumbnail);

    const photoOverlay = new kakao.maps.CustomOverlay({
        position: position,
        content: marker,
        clickable: true
    });
    photoOverlay.setMap(map);

    const preview = createPhotoPreview(photo);
    const previewOverlay = new kakao.maps.CustomOverlay({
        position: position,
        content: preview,
        clickable: true,
        yAnchor: 1.2,
        zIndex: 10
    });

    // 지역 변경 시 제거할 마커 및 미리보기 저장
    photoOverlays.push(photoOverlay, previewOverlay);

    // 마커에서 미리보기로 이동하는 동안에는 닫지 않도록 처리
    let closeTimer;
    function scheduleClose() {
        clearTimeout(closeTimer);
        closeTimer = setTimeout(() => previewOverlay.setMap(null), 100);
    }

    // 사진 마커 클릭 시 지도 중심 이동 및 게시글 정보 표시
    marker.addEventListener('click', () => {
        cancelPendingMove();
        clearTimeout(closeTimer);
        previewOverlay.setMap(null);
        map.panTo(position);
        renderSelectedPost(photo);

        // 게시글 위치와 가장 가까운 지역의 관측 정보 표시
        const regionId = nearestRegionId(position);
        if (regionId) {
            loadObservation(regionId);
        }
    });

    marker.addEventListener('mouseenter', () => {
        clearTimeout(closeTimer);
        previewOverlay.setMap(map);
    });
    marker.addEventListener('mouseleave', scheduleClose);
    preview.addEventListener('mouseenter', () => clearTimeout(closeTimer));
    preview.addEventListener('mouseleave', scheduleClose);
}

function createPhotoPreview(photo) {
    const preview = document.createElement('div');
    preview.className = 'photo-preview';

    const image = document.createElement('img');
    image.className = 'preview-image';
    image.onerror = () => image.remove();
    image.src = photo.thumbnailUrl;
    image.alt = photo.title;

    const title = document.createElement('h3');
    title.textContent = photo.title;

    const detail = document.createElement('div');
    detail.className = 'detail-text';
    const location = document.createElement('div');
    location.textContent = `위치 : ${photo.shootingLocationAddress ?? '정보 없음'}`;
    const time = document.createElement('div');
    time.textContent = `촬영일 : ${photo.shootingDate
        ? photo.shootingDate.replace('T', ' ').slice(0, 16)
        : '정보 없음'}`;
    const description = document.createElement('div');
    description.textContent = `좋아요 ${photo.likeCount} · 조회 ${photo.viewCount}`;
    detail.append(location, time, description);

    const link = document.createElement('a');
    link.href = `/posts/${photo.postId}`;
    link.textContent = '게시글 상세 보기';

    preview.append(image, title, detail, link);
    return preview;
}

function showMapError() {
    document.getElementById('mainMap').textContent = '지도를 불러오지 못했습니다.';
}

initMap().catch(showMapError);
