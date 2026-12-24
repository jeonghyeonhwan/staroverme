let regionRequestId = 0;

async function loadPopularPosts(regionId, requestId) {
    const list = document.getElementById('popularPostList');

    let url = '/api/posts?sort=likes&page=0';
    if (regionId) {
        url += `&regionId=${regionId}`;
    }

    const response = await fetch(url);
    if (!response.ok) {
        return;
    }

    const data = await response.json();
    if (requestId !== regionRequestId) {
        return;
    }
    list.innerHTML = '';

    data.postList.slice(0, 8).forEach(post => {
        const card = document.createElement('article');
        card.className = 'popular-post-card';

        const photo = document.createElement('div');
        photo.className = 'popular-post-photo';

        if (post.thumbnailUrl) {
            const img = document.createElement('img');
            img.src = post.thumbnailUrl;
            img.alt = post.title;
            photo.appendChild(img);
        }

        const body = document.createElement('div');
        body.className = 'popular-post-body';

        const title = document.createElement('h3');
        title.textContent = post.title;

        const meta = document.createElement('p');
        meta.textContent = `${post.writerNickname} · 좋아요 ${post.likeCount}`;

        body.append(title, meta);
        card.append(photo, body);
        card.addEventListener('click', () => renderSelectedPost(post));
        list.appendChild(card);
    });

    // 응답을 기다리는 동안 사용자가 클릭한 마커의 게시글을 유지한다.
    if (data.postList.length > 0 && !document.getElementById('selectedPost').hasChildNodes()) {
        renderSelectedPost(data.postList[0]);
    }
}

function renderSelectedPost(post) {
    const box = document.getElementById('selectedPost');
    box.innerHTML = '';

    if (post.thumbnailUrl) {
        const img = document.createElement('img');
        img.src = post.thumbnailUrl;
        img.alt = post.title;
        box.appendChild(img);
    }

    const title = document.createElement('h3');
    title.textContent = post.title;

    const meta = document.createElement('p');
    meta.textContent = `${post.writerNickname} · 좋아요 ${post.likeCount} · 조회 ${post.viewCount}`;

    const link = document.createElement('a');
    link.href = `/posts/${post.postId}`;
    link.textContent = '상세보기';

    box.append(title, meta, link);
}

async function loadObservationIndex(regionId, requestId) {
    const box = document.getElementById('observationIndex');
    if (!box) {
        return;
    }

    const url = regionId
        ? `/api/light-pollution/${regionId}`
        : '/api/light-pollution';

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error('관측 정보를 불러오지 못했습니다.');
    }

    const data = await response.json();
    if (requestId !== regionRequestId) {
        return;
    }
    const list = Array.isArray(data) ? data : [data];
    const values = list
        .map(item => Number(item.lightValue))
        .filter(value => !Number.isNaN(value));

    if (values.length === 0) {
        box.textContent = '아직 수집된 관측 정보가 없습니다.';
        return;
    }

    const average = values.reduce((sum, value) => sum + value, 0) / values.length;

    box.innerHTML = '';

    const row = document.createElement('div');
    row.className = 'observation-index-row';

    const name = document.createElement('span');
    name.textContent = regionId ? '광공해' : '광공해 평균';

    const value = document.createElement('strong');
    value.textContent = average.toFixed(2);

    row.append(name, value);
    box.appendChild(row);
}

async function loadObservationSpots(regionId) {
    const box = document.getElementById('observationSpotList');
    if (!box) {
        return;
    }

    let url = '/api/observation-spots';
    if (regionId) {
        url += `?regionId=${regionId}`;
    }

    const response = await fetch(url);
    if (!response.ok) {
        box.textContent = '관측 명소를 불러오지 못했습니다.';
        return;
    }

    const spots = await response.json();
    box.innerHTML = '';

    if (spots.length === 0) {
        box.textContent = '등록된 관측 명소가 없습니다.';
        return;
    }

    spots.forEach(spot => {
        const card = document.createElement('article');
        card.className = 'observation-spot-card';

        if (spot.imageUrl) {
            const img = document.createElement('img');
            img.src = spot.imageUrl;
            img.alt = spot.spotName;
            card.appendChild(img);
        }

        const title = document.createElement('h3');
        title.textContent = spot.spotName;

        const address = document.createElement('p');
        address.textContent = spot.address || '';

        card.append(title, address);
        box.appendChild(card);
    });
}

document.querySelectorAll('.region-filter button').forEach(button => {
    button.addEventListener('click', () => {
        document.querySelectorAll('.region-filter button').forEach(other => {
            other.classList.toggle('active', other === button);
        });
        loadPopularPosts(button.dataset.regionId);
        loadObservationIndex(button.dataset.regionId);
        loadObservationSpots(button.dataset.regionId);
const regionButtons = document.querySelectorAll('.region-filter button');

function loadRegionContent(regionId) {
    const requestId = ++regionRequestId;
    document.getElementById('selectedPost').replaceChildren();
    document.getElementById('popularPostList').replaceChildren();
    document.getElementById('observationIndex').replaceChildren();
    loadPopularPosts(regionId, requestId).catch(error => console.error('인기 사진 조회 실패', error));
    loadObservationIndex(regionId, requestId).catch(error => {
        if (requestId === regionRequestId) {
            document.getElementById('observationIndex').textContent = error.message;
        }
    });
}

// 필터 버튼과 지도가 동일한 지역 선택 로직을 사용한다.
function selectRegion(regionId, moveMap) {
    const selected = Array.from(regionButtons).find(button => button.dataset.regionId === regionId);
    if (!selected || (!moveMap && selected.classList.contains('active'))) {
        return;
    }

    regionButtons.forEach(button => {
        button.classList.toggle('active', button === selected);
        button.setAttribute('aria-pressed', String(button === selected));
    });
    const filter = selected.parentElement;
    if (filter.scrollWidth > filter.clientWidth) {
        filter.scrollLeft += selected.getBoundingClientRect().left - filter.getBoundingClientRect().left
            - (filter.clientWidth - selected.offsetWidth) / 2;
    }
    loadRegionContent(regionId);
    loadPhotoMarkers(regionId, moveMap);
}

regionButtons.forEach(button => {
    button.setAttribute('aria-pressed', String(button.classList.contains('active')));
    button.addEventListener('click', () => selectRegion(button.dataset.regionId, true));
});

loadRegionContent('');
