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

    try {
        await loadKakaoMap();
        createArchiveMap(container, groups);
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
}

initArchive();
