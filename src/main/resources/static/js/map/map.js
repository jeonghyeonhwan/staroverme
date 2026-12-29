// 지도 기능 주석 작성자 : 정몽현, 작성일 : 2026-12-24
const visibilityUrl = '/api/map/archive/visibility';
const visibilityHelp = {
    PUBLIC: '모든 회원이 볼 수 있습니다. 팔로워 전용 게시글은 팔로워에게만 보입니다.',
    FOLLOWER: '나를 팔로우한 회원만 볼 수 있습니다.',
    PRIVATE: '나만 볼 수 있습니다.'
};

function showArchiveError(error) {
    document.getElementById('mapMessage').textContent = mapErrorMessage(error);
    document.getElementById('subscriptionLink').hidden = error.code !== 1704;
    document.getElementById('mapNotice').hidden = false;
    document.querySelector('.map-layout').hidden = true;
    document.querySelector('.map-archive').hidden = true;
    document.getElementById('sharing').hidden = true;
}

function setupSharing(visibility) {
    const options = document.getElementById('visibilityOptions');
    const status = document.getElementById('sharingStatus');
    const select = value => {
        options.querySelectorAll('input').forEach(input => input.checked = input.value === value);
    };
    select(visibility);
    status.textContent = visibilityHelp[visibility];
    document.getElementById('sharing').hidden = false;
    options.addEventListener('change', async event => {
        const next = event.target.value;
        options.disabled = true;
        status.textContent = '저장 중…';
        try {
            await mapRequest(visibilityUrl, {
                method: 'PATCH',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({visibility: next})
            });
            visibility = next;
            status.textContent = visibilityHelp[visibility];
        } catch (error) {
            select(visibility);
            if (error.code === 1704) showArchiveError(error);
            status.textContent = mapErrorMessage(error);
        } finally {
            options.disabled = false;
        }
    });
}

async function loadSharing() {
    try {
        const settings = await mapRequest(visibilityUrl);
        setupSharing(settings.visibility);
    } catch (error) {
        document.getElementById('visibilityOptions').disabled = true;
        document.getElementById('sharingStatus').textContent = mapErrorMessage(error);
        document.getElementById('sharing').hidden = false;
        console.error(error);
    }
}

async function initArchive() {
    const container = document.getElementById('map');
    const list = document.getElementById('photoList');
    const ownerId = location.pathname.match(/^\/map\/(\d+)$/)?.[1];
    if (ownerId) {
        document.getElementById('mapTitle').textContent = '회원 촬영 지도';
        document.title = '회원 촬영 지도 - Stars over me';
        document.getElementById('photoListTitle').textContent = '촬영 사진';
        document.getElementById('photoHelp').textContent = '사진을 선택하면 게시글로 이동합니다.';
    }
    let groups;
    try {
        const photos = await mapRequest(ownerId ? '/api/map/archives/' + ownerId : '/api/map/archive');
        groups = renderPhotos(photos, list, Boolean(ownerId));
        document.getElementById('mapNotice').hidden = true;
        document.querySelector('.map-layout').hidden = false;
    } catch (error) {
        console.error(error);
        showArchiveError(error);
        return;
    }

    // 공개 범위 조회와 별개로 내 사진과 지도 표시
    if (!ownerId) void loadSharing();

    let photoMap;
    const sdk = loadKakaoMap();
    if (!ownerId) setupArchiveFilters(sdk, () => photoMap?.relayout());

    try {
        await sdk;
        photoMap = createArchiveMap(container, groups);
    } catch (error) {
        container.textContent = mapErrorMessage(error);
        console.error(error);
    }
}

function renderPhotos(photos, list, readOnly) {
    const groups = new Map();
    list.replaceChildren();
    if (!photos.length) {
        list.textContent = readOnly ? '공개된 사진이 없습니다.' : '촬영 위치가 있는 내 사진이 없습니다.';
        return groups;
    }

    const archive = document.querySelector('.map-archive');
    const cards = archive.querySelector('.map-archive-list');
    const regions = new Set();
    for (const photo of photos) {
        const item = document.getElementById('photoItem').content.firstElementChild.cloneNode(true);
        const card = document.getElementById('archiveCard').content.firstElementChild.cloneNode(true);
        for (const element of [item, card]) {
            const image = element.querySelector('img');
            image.src = photo.imageUrl;
            image.alt = photo.title;
            element.querySelector('strong').textContent = photo.title;
        }
        const checkbox = item.querySelector('input');
        item.querySelector('small').textContent = photo.location ?? '';
        if (readOnly) {
            const link = document.createElement('a');
            link.className = 'map-photo-item';
            link.href = '/posts/' + photo.postId;
            link.append(item.querySelector('img'), item.querySelector('span'));
            list.append(link);
        } else {
            checkbox.checked = photo.mapVisible;
            const status = item.querySelector('.visibility-status');
            checkbox.addEventListener('change', () => saveVisibility(photo, checkbox, status));
            list.append(item);
        }

        card.querySelector('a').href = '/posts/' + photo.postId;
        card.querySelector('span').textContent = photo.shootingDate?.slice(0, 16).replace('T', ' ') ?? '';
        cards.append(card);
        const key = photo.latitude + ',' + photo.longitude;
        if (!groups.has(key)) groups.set(key, []);
        groups.get(key).push({
            checkbox: readOnly ? null : checkbox,
            photo: {...photo, thumbnailUrl: photo.imageUrl, shootingLocationAddress: photo.location}
        });
        if (photo.regionId != null) regions.add(photo.regionId);
    }
    document.getElementById('photoCount').textContent = photos.length;
    document.getElementById('locationCount').textContent = groups.size;
    document.getElementById('regionCount').textContent = regions.size;
    archive.hidden = false;
    return groups;
}

async function saveVisibility(photo, checkbox, status) {
    const mapVisible = checkbox.checked;
    checkbox.disabled = true;
    status.textContent = '저장 중…';
    try {
        await mapRequest(`/api/map/archive/photos/${photo.photoId}/visibility`, {
            method: 'PATCH',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({mapVisible})
        });
        photo.mapVisible = mapVisible;
        status.textContent = '';
    } catch (error) {
        if (error.code === 1704) showArchiveError(error);
        checkbox.checked = photo.mapVisible;
        // 저장 실패 시 재요청 없이 마커만 복구
        checkbox.dispatchEvent(new Event('input'));
        status.textContent = mapErrorMessage(error);
        console.error(error);
    } finally {
        checkbox.disabled = false;
    }
}

function createArchiveMap(container, groups) {
    const map = new kakao.maps.Map(container, {
        center: new kakao.maps.LatLng(36.5, 128.0),
        level: 12
    });
    map.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
    map.addControl(new kakao.maps.MapTypeControl(), kakao.maps.ControlPosition.TOPRIGHT);

    const bounds = new kakao.maps.LatLngBounds();
    groups.forEach(items => {
        const {latitude, longitude} = items[0].photo;
        bounds.extend(new kakao.maps.LatLng(latitude, longitude));
        let marker;

        function updateMarker() {
            marker?.remove();
            const selected = items.filter(item => !item.checkbox || item.checkbox.checked).map(item => item.photo);
            // 같은 위치의 사진만 정렬하고 사진 목록 순서는 유지
            selected.sort((a, b) => b.likeCount - a.likeCount || b.viewCount - a.viewCount
                || b.postId - a.postId);
            marker = selected.length ? createPhotoMarker(map, selected) : null;
        }

        items.forEach(item => item.checkbox?.addEventListener('input', updateMarker));
        updateMarker();
    });

    if (groups.size === 1) {
        map.setCenter(bounds.getSouthWest());
        map.setLevel(6);
    } else if (groups.size > 1) {
        map.setBounds(bounds, 60, 85, 60, 50);
    }
    setPhotoMarkerSize(map, container);
    kakao.maps.event.addListener(map, 'zoom_changed', () => setPhotoMarkerSize(map, container));
    return map;
}

function setupArchiveFilters(sdk, restorePhotos) {
    const filters = document.getElementById('archiveFilters');
    const [photos, favorites] = filters.querySelectorAll('button');
    const help = document.getElementById('photoHelp');
    const photoHelp = help.textContent;
    const archive = document.querySelector('.map-archive');
    const hasPhotos = !archive.hidden;
    const list = document.getElementById('favoriteList');
    const canvas = document.getElementById('favoriteMap');
    let spotMap;
    let markers = [];
    let requestId = 0;
    filters.hidden = false;

    function select(showFavorites) {
        photos.setAttribute('aria-pressed', String(!showFavorites));
        favorites.setAttribute('aria-pressed', String(showFavorites));
        help.textContent = showFavorites
            ? '이름을 누르면 지도가 이동합니다. 별을 누르면 상세 정보를 볼 수 있습니다.'
            : photoHelp;
        document.getElementById('photoList').hidden = showFavorites;
        document.getElementById('photoStats').hidden = showFavorites;
        document.getElementById('map').hidden = showFavorites;
        document.querySelector('.map-column').classList.toggle('show-favorites', showFavorites);
        archive.hidden = showFavorites || !hasPhotos;
        list.hidden = canvas.hidden = !showFavorites;
        document.getElementById('favoriteStats').hidden = true;
    }

    async function showFavorites() {
        const id = ++requestId;
        select(true);
        markers.forEach(marker => marker.setMap(null));
        markers = [];
        list.textContent = '관심 관측지를 불러오는 중입니다.';
        let spots;
        try {
            spots = await mapRequest('/api/observation-spots/favorites');
        } catch (error) {
            if (id === requestId) list.textContent = mapErrorMessage(error);
            return;
        }
        if (id !== requestId) return;
        list.replaceChildren();
        if (!spots.length) {
            const link = document.createElement('a');
            link.href = '/spots';
            link.className = 'favorite-browse';
            link.textContent = '관측지 둘러보기 →';
            list.append('등록한 관심 관측지가 없습니다.', link);
        }
        document.getElementById('favoriteCount').textContent = spots.length;
        document.getElementById('favoriteRegions').textContent = new Set(spots.map(s => s.regionId)).size;
        document.getElementById('favoriteStats').hidden = false;
        const rows = spots.map(spot => createFavoriteRow(list, spot));

        try {
            await sdk;
            if (id !== requestId) return;
            const center = new kakao.maps.LatLng(36.5, 128);
            if (!spotMap) {
                spotMap = new kakao.maps.Map(canvas, {center, level: 12});
                spotMap.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
            }
            spotMap.relayout();
            const bounds = new kakao.maps.LatLngBounds();
            spots.forEach((spot, index) => {
                const position = new kakao.maps.LatLng(spot.latitude, spot.longitude);
                bounds.extend(position);
                const pin = document.createElement('a');
                pin.href = '/spots/' + spot.spotId;
                pin.className = 'favorite-pin';
                pin.title = spot.spotName + ' 상세 보기';
                pin.setAttribute('aria-label', pin.title);
                pin.textContent = '★';
                markers.push(new kakao.maps.CustomOverlay({
                    map: spotMap, position, content: pin, clickable: true, yAnchor: 0.5
                }));
                rows[index].disabled = false;
                rows[index].onclick = () => {
                    spotMap.setLevel(5);
                    spotMap.setCenter(position);
                    pin.focus({preventScroll: true});
                };
            });
            if (spots.length > 1) {
                spotMap.setBounds(bounds, 60, 60, 60, 60);
            } else {
                spotMap.setLevel(spots.length ? 6 : 12);
                spotMap.setCenter(spots.length ? bounds.getSouthWest() : center);
            }
        } catch (error) {
            if (id === requestId) canvas.textContent = mapErrorMessage(error);
        }
    }

    photos.onclick = () => {
        ++requestId;
        select(false);
        restorePhotos();
    };
    favorites.onclick = showFavorites;
    // 다른 탭의 등록 변경이나 상세 화면에서 복귀한 경우 목록을 다시 조회한다.
    document.addEventListener('visibilitychange', () => {
        if (!document.hidden && !list.hidden) showFavorites();
    });
    window.addEventListener('pageshow', event => {
        if (event.persisted && !list.hidden) showFavorites();
    });
}

function createFavoriteRow(list, spot) {
    const row = document.createElement('div');
    row.className = 'favorite-row';
    const focus = document.createElement('button');
    focus.type = 'button';
    focus.disabled = true;
    const name = document.createElement('strong');
    name.textContent = spot.spotName;
    const address = document.createElement('small');
    address.textContent = spot.address ?? '';
    focus.append(name, address);
    const detail = document.createElement('a');
    detail.href = '/spots/' + spot.spotId;
    detail.textContent = '상세';
    detail.setAttribute('aria-label', spot.spotName + ' 상세 보기');
    row.append(focus, detail);
    list.append(row);
    return focus;
}

initArchive();
