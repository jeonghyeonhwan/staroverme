(() => {
    const keywordInput = document.getElementById('placeKeyword');
    const searchButton = document.getElementById('placeSearchButton');
    const resultList = document.getElementById('placeResultList');
    const addressInput = document.getElementById('shootingLocationAddress');
    const latitudeInput = document.getElementById('latitude');
    const longitudeInput = document.getElementById('longitude');
    const mapContainer = document.getElementById('placeMap');

    if (!keywordInput || typeof kakao === 'undefined') {
        return;
    }

    const startPosition = latitudeInput.value && longitudeInput.value
        ? new kakao.maps.LatLng(Number(latitudeInput.value), Number(longitudeInput.value))
        : new kakao.maps.LatLng(36.5, 128.0);

    const map = new kakao.maps.Map(mapContainer, {
        center: startPosition,
        level: latitudeInput.value ? 6 : 12
    });
    const marker = new kakao.maps.Marker({position: startPosition});
    if (latitudeInput.value && longitudeInput.value) {
        marker.setMap(map);
    }

    const places = new kakao.maps.services.Places();
    const geocoder = new kakao.maps.services.Geocoder();

    function selectPlace(address, latitude, longitude) {
        addressInput.value = address;
        latitudeInput.value = latitude;
        longitudeInput.value = longitude;

        const position = new kakao.maps.LatLng(latitude, longitude);
        marker.setPosition(position);
        marker.setMap(map);
        map.setCenter(position);
        map.setLevel(6);
        resultList.innerHTML = '';
    }

    function searchPlaces() {
        const keyword = keywordInput.value.trim();
        if (!keyword) {
            return;
        }

        places.keywordSearch(keyword, (results, status) => {
            resultList.innerHTML = '';
            if (status !== kakao.maps.services.Status.OK) {
                resultList.innerHTML = '<li>검색 결과가 없습니다.</li>';
                return;
            }

            results.slice(0, 5).forEach(place => {
                const item = document.createElement('li');
                const button = document.createElement('button');
                button.type = 'button';
                button.textContent = `${place.place_name} · ${place.road_address_name || place.address_name}`;
                button.addEventListener('click', () => {
                    selectPlace(
                        place.road_address_name || place.address_name,
                        Number(place.y),
                        Number(place.x)
                    );
                });
                item.appendChild(button);
                resultList.appendChild(item);
            });
        });
    }

    searchButton.addEventListener('click', searchPlaces);
    keywordInput.addEventListener('keydown', event => {
        if (event.key === 'Enter') {
            event.preventDefault();
            searchPlaces();
        }
    });

    kakao.maps.event.addListener(map, 'click', event => {
        const latitude = event.latLng.getLat();
        const longitude = event.latLng.getLng();

        geocoder.coord2Address(longitude, latitude, (results, status) => {
            const address = status === kakao.maps.services.Status.OK && results[0]
                ? (results[0].road_address?.address_name || results[0].address.address_name)
                : addressInput.value;
            selectPlace(address, latitude, longitude);
        });
    });
})();