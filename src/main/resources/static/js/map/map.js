(() => {
    const container = document.getElementById('map');
    if (!container || typeof kakao === 'undefined') {
        return;
    }

    const map = new kakao.maps.Map(container, {
        center: new kakao.maps.LatLng(36.5, 128.0),
        level: 12
    });

    map.addControl(
        new kakao.maps.ZoomControl(),
        kakao.maps.ControlPosition.RIGHT
    );
    map.addControl(
        new kakao.maps.MapTypeControl(),
        kakao.maps.ControlPosition.TOPRIGHT
    );

    document.querySelectorAll('.map-photo-item').forEach(item => {
        const position = new kakao.maps.LatLng(
            Number(item.dataset.latitude),
            Number(item.dataset.longitude)
        );

        const marker = new kakao.maps.Marker({position});
        marker.setMap(map);

        const title = item.querySelector('strong').textContent;
        const infoWindow = new kakao.maps.InfoWindow({
            content: `<div style="padding:8px 12px;font-size:13px;">${title}</div>`
        });

        kakao.maps.event.addListener(marker, 'click', () => {
            infoWindow.open(map, marker);
        });

        item.querySelector('input').addEventListener('change', event => {
            marker.setMap(event.target.checked ? map : null);
            if (!event.target.checked) {
                infoWindow.close();
            }
        });
    });
})();