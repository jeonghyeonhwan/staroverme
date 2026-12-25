// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
const CITY_LEVEL = 8;
const NATIONAL_LEVEL = 12;

function setPhotoMarkerSize(map, container) {
    const level = map.getLevel();
    let size = 70;
    if (level >= 13) {
        size = 36;
    } else if (level >= NATIONAL_LEVEL) {
        size = 44;
    } else if (level > CITY_LEVEL) {
        size = 56;
    }
    container.style.setProperty('--marker-size', size + 'px');
}

function createPhotoMarker(map, photos, onSelect, onNavigate) {
    const photo = photos[0];
    const position = new kakao.maps.LatLng(photo.latitude, photo.longitude);

    const marker = document.createElement('button');
    marker.type = 'button';
    marker.className = 'photo-marker';
    bindPhotoClick(marker, selectPhoto);
    if (photos.length > 1) marker.dataset.photoCount = photos.length;

    const photoOverlay = new kakao.maps.CustomOverlay({
        position: position,
        content: marker,
        clickable: true
    });
    photoOverlay.setMap(map);

    const preview = document.createElement('div');
    preview.className = 'photo-preview';
    let index = 0;
    const details = document.createElement('div');
    preview.append(details);

    function showPhoto(nextIndex) {
        index = (nextIndex + photos.length) % photos.length;
        const current = photos[index];
        marker.setAttribute('aria-label', photos.length > 1
            ? current.title + ' (' + (index + 1) + '/' + photos.length + ')' : current.title);
        const thumbnail = document.createElement('img');
        thumbnail.alt = '';
        thumbnail.onerror = () => thumbnail.replaceWith('★');
        thumbnail.src = current.thumbnailUrl;
        marker.replaceChildren(thumbnail);
        details.replaceChildren(createPhotoPreview(current, selectPhoto));
        if (photos.length > 1) counter.textContent = (index + 1) + ' / ' + photos.length;
    }

    const counter = document.createElement('span');
    if (photos.length > 1) {
        const controls = document.createElement('div');
        controls.className = 'photo-navigation';
        function navigationButton(label, step) {
            const button = document.createElement('button');
            button.type = 'button';
            button.textContent = label;
            button.addEventListener('click', () => {
                showPhoto(index + step);
                // 미리보기 종료 시 대표 사진으로 복귀하고 상세보기는 유지
                onNavigate?.(photos[index]);
            });
            return button;
        }
        controls.append(navigationButton('이전', -1), counter, navigationButton('다음', 1));
        preview.append(controls);
    }
    showPhoto(0);

    // 미리보기의 투명한 영역이 아래 사진 클릭을 막지 않도록 처리
    const anchor = document.createElement('div');
    anchor.style.width = '0';
    anchor.style.height = '0';
    anchor.style.pointerEvents = 'none';
    preview.style.pointerEvents = 'auto';
    anchor.appendChild(preview);
    const previewOverlay = new kakao.maps.CustomOverlay({
        position, content: anchor, clickable: true, zIndex: 10,
        xAnchor: 0, yAnchor: 0
    });

    let closeTimer;
    function close() {
        clearTimeout(closeTimer);
        previewOverlay.setMap(null);
        if (index !== 0) showPhoto(0);
    }

    function open() {
        clearTimeout(closeTimer);
        previewOverlay.setMap(map);
        // 지도 가장자리에서도 상세 링크가 보이도록 미리보기 위치 조정
        const area = marker.closest('.map-canvas, #mainMap').getBoundingClientRect();
        const point = marker.getBoundingClientRect();
        preview.style.maxHeight = (area.height - 8) + 'px';
        preview.style.maxWidth = (area.width - 8) + 'px';
        const x = point.left + point.width / 2;
        const y = point.top + point.height / 2;
        const halfWidth = preview.offsetWidth / 2;
        const halfHeight = preview.offsetHeight / 2;
        let centerX = Math.max(area.left + halfWidth, Math.min(x, area.right - halfWidth));
        let centerY = Math.max(area.top + halfHeight, Math.min(y, area.bottom - halfHeight));
        if (point.top - area.top >= preview.offsetHeight + 4) {
            centerY = point.top - halfHeight - 4;
        } else if (area.bottom - point.bottom >= preview.offsetHeight + 4) {
            centerY = point.bottom + halfHeight + 4;
        } else if (area.right - point.right >= preview.offsetWidth + 4) {
            centerX = point.right + halfWidth + 4;
        } else if (point.left - area.left >= preview.offsetWidth + 4) {
            centerX = point.left - halfWidth - 4;
        } else {
            // 좁은 화면에서 미리보기가 사진을 가리지 않도록 위치 조정
            const above = point.top - area.top;
            const below = area.bottom - point.bottom;
            preview.style.maxHeight = Math.max(above, below) - 4 + 'px';
            centerY = above > below ? point.top - preview.offsetHeight / 2 - 4
                : point.bottom + preview.offsetHeight / 2 + 4;
        }
        preview.style.transform = `translate(-50%, -50%) translate(${centerX - x}px, ${centerY - y}px)`;
    }

    function scheduleClose() {
        clearTimeout(closeTimer);
        closeTimer = setTimeout(close, 100);
    }

    function selectPhoto() {
        // 미리보기를 닫으면 첫 사진으로 돌아가서 선택한 게시글을 먼저 저장
        const selected = photos[index];
        if (onSelect) {
            close();
            onSelect(map, position, selected);
        } else {
            focusPhoto(map, position);
            open();
        }
    }
    marker.addEventListener('mouseenter', open);
    marker.addEventListener('mouseleave', scheduleClose);
    preview.addEventListener('mouseenter', () => clearTimeout(closeTimer));
    preview.addEventListener('mouseleave', scheduleClose);

    return {
        remove() {
            close();
            photoOverlay.setMap(null);
        }
    };
}

function bindPhotoClick(button, select) {
    // 버튼을 누를 때 지도 드래그 방지
    for (const type of ['pointerdown', 'mousedown', 'touchstart']) {
        button.addEventListener(type, event => event.stopPropagation(), {capture: true});
    }
    button.addEventListener('click', event => {
        event.stopPropagation();
        select();
    }, {capture: true});
}

function focusPhoto(map, position) {
    if (map.getLevel() > 6) map.setLevel(6, {animate: false});
    map.setCenter(position);
}

function createPhotoPreview(photo, selectPhoto) {
    const preview = document.createElement('div');

    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'preview-select';
    bindPhotoClick(button, selectPhoto);
    const image = document.createElement('img');
    image.className = 'preview-image';
    image.onerror = () => button.remove();
    image.src = photo.thumbnailUrl;
    image.alt = photo.title;
    button.appendChild(image);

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

    preview.append(button, title, detail, link);
    return preview;
}
