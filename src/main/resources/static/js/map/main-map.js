async function initMap() {

    // 카카오 JavaScript 키 조회
    const response = await fetch('/api/map/config');

    if (!response.ok) {
        throw new Error('지도 설정을 불러오지 못했습니다.');
    }

    const config = await response.json();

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
        // 높이가 작은 지도에서도 남북으로 떨어진 사진이 함께 보이도록 조정
        level: container.clientHeight < 500 ? 13 : 12
    };

    const map = new kakao.maps.Map(container, options);

    map.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
    map.addControl(new kakao.maps.MapTypeControl(), kakao.maps.ControlPosition.TOPRIGHT);

    loadPhotoMarkers(map).catch(error => console.error('사진 마커 조회 실패', error));
}

async function loadPhotoMarkers(map) {
    const response = await fetch('/api/map/markers');

    if (!response.ok) {
        throw new Error('사진 목록을 불러오지 못했습니다.');
    }

    const photos = await response.json();

    photos.forEach(photo => {
        createPhotoMarker(map, photo);
    });
}

function createPhotoMarker(map, photo) {
    const position = new kakao.maps.LatLng(photo.latitude, photo.longitude);

    const marker = document.createElement('img');
    marker.className = 'photo-marker';
    marker.src = photo.imageUrl;
    marker.alt = photo.title;

    const photoOverlay = new kakao.maps.CustomOverlay({
        position: position,
        content: marker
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

    // 마커에서 미리보기로 이동하는 동안에는 닫지 않도록 처리
    let closeTimer;
    function scheduleClose() {
        clearTimeout(closeTimer);
        closeTimer = setTimeout(() => previewOverlay.setMap(null), 100);
    }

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
    image.src = photo.imageUrl;
    image.alt = photo.title;

    const title = document.createElement('h3');
    title.textContent = photo.title;

    const detail = document.createElement('div');
    detail.className = 'detail-text';
    const location = document.createElement('div');
    location.textContent = `위치 : ${photo.location}`;
    const time = document.createElement('div');
    time.textContent = `시간 : ${photo.shootingTime}`;
    const description = document.createElement('div');
    description.textContent = `내용 : ${photo.description}`;
    detail.append(location, time, description);

    const link = document.createElement('a');
    link.href = photo.postUrl;
    link.textContent = '상세 보기';

    preview.append(image, title, detail, link);
    return preview;
}

function showMapError() {
    document.getElementById('mainMap').textContent = '지도를 불러오지 못했습니다.';
}

initMap().catch(showMapError);
