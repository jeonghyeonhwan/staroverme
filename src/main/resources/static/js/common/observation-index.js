async function loadObservationIndex(box, regionId) {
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
    const list = Array.isArray(data) ? data : [data];
    const values = list
        .map(item => Number(item.lightValue))
        .filter(value => !Number.isNaN(value));

    if (values.length === 0) {
        box.textContent = '아직 수집된 관측 정보가 없습니다.';
        return;
    }

    const average = values.reduce((sum, value) => sum + value, 0) / values.length;
    box.replaceChildren();

    const row = document.createElement('div');
    row.className = 'observation-index-row';

    const name = document.createElement('span');
    name.textContent = regionId ? '광공해' : '광공해 평균';

    const value = document.createElement('strong');
    value.textContent = average.toFixed(2);

    row.append(name, value);
    box.appendChild(row);
}