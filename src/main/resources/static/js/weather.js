// 작성자 : 박지훈, 작성일 : 2026-12-24
// SCR-01 메인 홈 : 선택한 지역의 현재 날씨 표시 (BE : GET /api/weather/{regionId})
// main.js의 loadObservation이 loadWeather를 호출함 (지역 버튼, 지도 마커 클릭)
const DEFAULT_REGION_ID = '1';      // 전국을 고르면 기본 지역(서울) 날씨를 표시
const PM10_LIMIT_LIST = [30, 80, 150];  // 환경부 기준 : 좋음, 보통, 나쁨의 최댓값
const PM25_LIMIT_LIST = [15, 35, 75];
const DUST_GRADE_LIST = ['좋음', '보통', '나쁨', '매우 나쁨'];

let weatherRequestId = 0;

// 아직 수집되지 않은 값은 "-"로 표시
function formatWeather(value, unit) {
    return value === null ? '-' : `${value}${unit}`;
}

function formatDust(value, limitList) {
    if (value === null) {
        return '-';
    }
    const index = limitList.findIndex(limit => value <= limit);
    const grade = DUST_GRADE_LIST[index === -1 ? limitList.length : index];
    return `${value}㎍/㎥ (${grade})`;
}

function createWeatherRow(label, text) {
    const row = document.createElement('div');
    row.className = 'observation-index-row';

    const name = document.createElement('span');
    name.textContent = label;

    const value = document.createElement('strong');
    value.textContent = text;

    row.append(name, value);
    return row;
}

function getRegionName(regionId) {
    return document.querySelector(`.region-filter button[data-region-id="${regionId}"]`).textContent;
}

function renderWeather(box, regionId, weather) {
    const title = document.createElement('p');
    title.className = 'weather-title';
    title.textContent = `${getRegionName(regionId)} 날씨 · ${new Date(weather.targetAt).getHours()}시 기준`;

    box.replaceChildren(
        title,
        createWeatherRow('기온', formatWeather(weather.temperature, '℃')),
        createWeatherRow('습도', formatWeather(weather.humidity, '%')),
        createWeatherRow('강수확률', formatWeather(weather.precipitationProb, '%')),
        createWeatherRow('구름량', formatWeather(weather.cloudCover, '%')),
        createWeatherRow('미세먼지', formatDust(weather.pm10, PM10_LIMIT_LIST)),
        createWeatherRow('초미세먼지', formatDust(weather.pm25, PM25_LIMIT_LIST))
    );
}

async function loadWeather(selectedRegionId) {
    const box = document.getElementById('weatherInfo');
    const regionId = selectedRegionId || DEFAULT_REGION_ID;
    const requestId = ++weatherRequestId;
    box.replaceChildren();

    let weather = null;
    let message = '';
    try {
        const response = await fetch(`/api/weather/${regionId}`);
        if (response.ok) {
            weather = await response.json();
        } else {
            message = response.status === 404
                ? '아직 수집된 날씨 정보가 없습니다.'
                : '날씨 정보를 불러오지 못했습니다.';
        }
    } catch (error) {
        console.error('날씨 조회 실패', error);
        message = '날씨 정보를 불러오지 못했습니다.';
    }

    // 응답을 기다리는 동안 다른 지역을 골랐으면 무시
    if (requestId !== weatherRequestId) {
        return;
    }
    if (weather) {
        renderWeather(box, regionId, weather);
    } else {
        box.textContent = `${getRegionName(regionId)} : ${message}`;
    }
}
