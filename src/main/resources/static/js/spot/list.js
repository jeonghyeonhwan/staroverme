async function loadSpotList(regionId) {
    const box = document.getElementById('spotList');
    const url = regionId
        ? `/api/observation-spots?regionId=${regionId}`
        : '/api/observation-spots';

    const response = await fetch(url);
    if (!response.ok) {
        box.textContent = '관측 명소를 불러오지 못했습니다.';
        return;
    }

    const spots = await response.json();
    box.replaceChildren();

    if (spots.length === 0) {
        box.textContent = '등록된 관측 명소가 없습니다.';
        return;
    }

    spots.forEach(spot => {
        const card = document.createElement('a');
        card.className = 'spot-list-card';
        card.href = `/spots/${spot.spotId}`;

        const title = document.createElement('h2');
        title.textContent = spot.spotName;

        const address = document.createElement('p');
        address.textContent = spot.address;

        card.append(title, address);
        box.appendChild(card);
    });
}

document.querySelectorAll('.spot-region-filter button').forEach(button => {
    button.addEventListener('click', () => {
        document.querySelectorAll('.spot-region-filter button')
            .forEach(item => item.classList.remove('active'));
        button.classList.add('active');
        loadSpotList(button.dataset.regionId);
    });
});

loadSpotList('');