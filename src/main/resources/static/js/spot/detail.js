async function loadSpotMap() {
    const container = document.getElementById('spotMap');
    if (!container) {
        return;
    }

    const response = await fetch('/api/map/config');
    if (!response.ok) {
        return;
    }

    const config = await response.json();
    const script = document.createElement('script');
    script.src = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${config.kakaoJavascriptKey}&autoload=false`;
    script.onload = () => {
        kakao.maps.load(() => {
            const position = new kakao.maps.LatLng(
                Number(container.dataset.latitude),
                Number(container.dataset.longitude)
            );
            const map = new kakao.maps.Map(container, {
                center: position,
                level: 6
            });
            map.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
            new kakao.maps.Marker({
                map,
                position,
                title: container.dataset.name
            });
        });
    };
    document.head.appendChild(script);
}

loadSpotMap();

async function loadNearbyPosts() {
    const box = document.getElementById('nearbyPostList');
    if (!box) {
        return;
    }

    const response = await fetch(`/api/observation-spots/${box.dataset.spotId}/nearby-posts`);
    if (!response.ok) {
        box.textContent = '근처 사진을 불러오지 못했습니다.';
        return;
    }

    const posts = await response.json();
    if (posts.length === 0) {
        box.textContent = '근처에 등록된 사진이 없습니다.';
        return;
    }

    posts.forEach(post => {
        const card = document.createElement('a');
        card.className = 'nearby-post-card';
        card.href = `/posts/${post.postId}`;

        if (post.thumbnailUrl) {
            const img = document.createElement('img');
            img.src = post.thumbnailUrl;
            img.alt = post.title;
            card.appendChild(img);
        }

        const title = document.createElement('h3');
        title.textContent = post.title;

        const distance = document.createElement('p');
        distance.textContent = `${post.distanceKm.toFixed(1)}km`;

        card.append(title, distance);
        box.appendChild(card);
    });
}

loadNearbyPosts();

async function loadSpotObservationIndex() {
    const box = document.getElementById('spotObservationIndex');
    if (!box) {
        return;
    }

    const response = await fetch(`/api/light-pollution/${box.dataset.regionId}`);
    if (!response.ok) {
        box.textContent = '아직 수집된 관측 정보가 없습니다.';
        return;
    }

    const data = await response.json();
    box.textContent = `광공해 ${Number(data.lightValue).toFixed(2)}`;
}

loadSpotObservationIndex();

const favoriteSpotButton = document.getElementById('favoriteSpotButton');

if (favoriteSpotButton) {
    favoriteSpotButton.addEventListener('click', async () => {
        const response = await fetch(
            `/api/observation-spots/${favoriteSpotButton.dataset.spotId}/favorite`,
            { method: 'POST' }
        );

        if (response.status === 401) {
            location.href = `/login?redirect=${location.pathname}`;
            return;
        }

        if (response.status === 403) {
            alert('유료 회원만 관심 관측지를 등록할 수 있습니다.');
            return;
        }

        if (!response.ok) {
            alert('관심 관측지 등록에 실패했습니다.');
            return;
        }

        const data = await response.json();
        favoriteSpotButton.textContent = data.favorite
            ? '관심 관측지 해제'
            : '관심 관측지 등록';
    });
}