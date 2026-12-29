// 작성일 : 2026-12-24 (날씨 표시 추가 : 박지훈)
// 관측 정보(관측지수, 날씨, 광공해) 공통 위젯 : loadObservationIndex(표시할 요소, 지역 번호)
// 관측지수 GET /api/observation-index/{regionId}, 날씨 GET /api/weather/{regionId}, 광공해 GET /api/light-pollution/{regionId}
const DEFAULT_REGION_ID = '1';      // 전국을 고르면 기본 지역(서울) 날씨를 표시
const PM10_LIMIT_LIST = [30, 80, 150];  // 환경부 기준 : 좋음, 보통, 나쁨의 최댓값
const PM25_LIMIT_LIST = [15, 35, 75];
const DUST_GRADE_LIST = ['좋음', '보통', '나쁨', '매우 나쁨'];
const SCORE_GRADE_LIST = [      // 관측지수 등급 : 최소 점수가 높은 순서
    { min: 80, name: '매우 좋음', color: 'good' },
    { min: 60, name: '좋음', color: 'good' },
    { min: 40, name: '보통', color: 'normal' },
    { min: 20, name: '나쁨', color: 'bad' },
    { min: 0, name: '매우 나쁨', color: 'bad' }
];
const DIPPER_STAR_LIST = [      // 북두칠성 별 좌표 (불이 켜지는 순서)
    [58, 96], [144, 75], [219, 99], [295, 127], [326, 210], [450, 213], [471, 124]
];

// 요소별 마지막 요청 번호 (늦게 도착한 이전 지역의 응답을 무시하기 위함)
const observationRequestMap = new WeakMap();
let regionNameMapPromise;

// useDipper : true 면 관측지수를 북두칠성 그림으로 표시 (메인 화면)
async function loadObservationIndex(box, regionId, useDipper = false) {
    if (!box) {
        return;
    }

    const requestId = (observationRequestMap.get(box) ?? 0) + 1;
    observationRequestMap.set(box, requestId);
    box.replaceChildren();

    const [scoreElementList, weatherElementList, lightElementList] = await Promise.all([
        getScoreElementList(regionId || DEFAULT_REGION_ID, useDipper),
        getWeatherElementList(regionId || DEFAULT_REGION_ID),
        getLightElementList(regionId)
    ]);

    if (requestId !== observationRequestMap.get(box)) {
        return;
    }
    box.replaceChildren(...scoreElementList, ...weatherElementList, ...lightElementList);
}

// 관측지수 : 조회에 실패하면 안내 문구를 반환
async function getScoreElementList(regionId, useDipper) {
    const regionName = await getRegionName(regionId);

    try {
        const response = await fetch(`/api/observation-index/${regionId}`);
        if (response.status === 404) {
            return [createObservationText(`${regionName} 관측지수 : 아직 계산된 정보가 없습니다.`)];
        }
        if (!response.ok) {
            throw new Error(`관측지수 조회 실패 : ${response.status}`);
        }

        const index = await response.json();
        const label = `${regionName} · ${new Date(index.targetAt).getHours()}시 기준`;
        if (useDipper) {
            return [createObservationText(label), createDipper(index.score)];
        }
        const row = createObservationRow(label, formatScore(index.score));
        row.classList.add('observation-index-score');
        return [row];
    } catch (error) {
        console.error(error);
        return [createObservationText(`${regionName} 관측지수 : 정보를 불러오지 못했습니다.`)];
    }
}

// 날씨 : 조회에 실패하면 안내 문구를 반환
async function getWeatherElementList(regionId) {
    const regionName = await getRegionName(regionId);

    try {
        const response = await fetch(`/api/weather/${regionId}`);
        if (response.status === 404) {
            return [createObservationText(`${regionName} 날씨 : 아직 수집된 정보가 없습니다.`)];
        }
        if (!response.ok) {
            throw new Error(`날씨 조회 실패 : ${response.status}`);
        }

        const weather = await response.json();
        return [
            createObservationText(`${regionName} 날씨 · ${new Date(weather.targetAt).getHours()}시 기준`),
            createObservationRow('기온', formatWeather(weather.temperature, '℃')),
            createObservationRow('습도', formatWeather(weather.humidity, '%')),
            createObservationRow('강수확률', formatWeather(weather.precipitationProb, '%')),
            createObservationRow('구름량', formatWeather(weather.cloudCover, '%')),
            createObservationRow('월령', formatMoon(weather.moonAge, weather.moonPhase)),
            createObservationRow('월출 / 월몰', formatMoonTime(weather.moonrise, weather.moonset)),
            createObservationRow('미세먼지', formatDust(weather.pm10, PM10_LIMIT_LIST)),
            createObservationRow('초미세먼지', formatDust(weather.pm25, PM25_LIMIT_LIST))
        ];
    } catch (error) {
        console.error(error);
        return [createObservationText(`${regionName} 날씨 : 정보를 불러오지 못했습니다.`)];
    }
}

// 광공해 : 지역이 없으면(전국) 전체 평균을 표시
async function getLightElementList(regionId) {
    const url = regionId
        ? `/api/light-pollution/${regionId}`
        : '/api/light-pollution';

    try {
        const response = await fetch(url);
        if (!response.ok && response.status !== 404) {
            throw new Error(`광공해 조회 실패 : ${response.status}`);
        }

        const data = response.ok ? await response.json() : [];
        const valueList = (Array.isArray(data) ? data : [data])
            .map(item => Number(item.lightValue))
            .filter(value => !Number.isNaN(value));

        if (valueList.length === 0) {
            return [createObservationText('광공해 : 아직 수집된 정보가 없습니다.')];
        }

        const average = valueList.reduce((sum, value) => sum + value, 0) / valueList.length;
        return [createObservationRow(regionId ? '광공해' : '광공해 평균', average.toFixed(2))];
    } catch (error) {
        console.error(error);
        return [createObservationText('광공해 : 정보를 불러오지 못했습니다.')];
    }
}

// 지역 이름은 처음 한 번만 조회
async function getRegionName(regionId) {
    regionNameMapPromise ??= loadRegionNameMap();
    const regionNameMap = await regionNameMapPromise;
    return regionNameMap.get(String(regionId)) ?? '선택한 지역';
}

async function loadRegionNameMap() {
    try {
        const response = await fetch('/api/map/regions');
        if (!response.ok) {
            throw new Error(`지역 조회 실패 : ${response.status}`);
        }
        const regionList = await response.json();
        return new Map(regionList.map(region => [String(region.regionId), region.regionName]));
    } catch (error) {
        console.error(error);
        return new Map();
    }
}

// 아직 수집되지 않은 값은 "-"로 표시
function formatWeather(value, unit) {
    return value === null ? '-' : `${value}${unit}`;
}

// 월령 뒤에 달의 위상을 붙여 표시 : 19.5일(기우는 달)
function formatMoon(moonAge, moonPhase) {
    const text = formatWeather(moonAge, '일');
    return moonPhase ? `${text}(${moonPhase})` : text;
}

// 월출, 월몰 시각 : 21:00 / 내일 11:00 (월몰이 월출보다 이르면 다음날 지는 것)
// 월출만 null 이면 달이 뜨지 않는 날이므로 "없음", 월몰이 null 이면 수집 전이므로 "-"
function formatMoonTime(moonrise, moonset) {
    if (moonrise === null && moonset === null) {
        return '-';
    }
    const riseText = moonrise === null ? '없음' : moonrise.slice(0, 5);
    if (moonset === null) {
        return `${riseText} / -`;
    }
    const isTomorrow = moonrise !== null && moonset < moonrise;
    return `${riseText} / ${isTomorrow ? '내일 ' : ''}${moonset.slice(0, 5)}`;
}

function findScoreGrade(score) {
    return SCORE_GRADE_LIST.find(item => score >= item.min);
}

function formatScore(score) {
    return `${score}점 (${findScoreGrade(score).name})`;
}

// 관측지수 그림 : 점수만큼 북두칠성 별 7개에 불이 켜짐 (57점 → 4개)
function createDipper(score) {
    const grade = findScoreGrade(score);
    const starCount = DIPPER_STAR_LIST.length;
    const litCount = Math.round(score * starCount / 100);

    const svg = createSvgElement('svg', {
        viewBox: '0 0 550 292', class: 'dipper', role: 'img', 'aria-label': `관측지수 ${formatScore(score)}`
    });

    // 1. 선 : 양 끝의 별이 모두 켜지면 실선 (마지막 선은 7번 별과 4번 별을 이어 국자 모양을 닫음)
    const lineList = DIPPER_STAR_LIST.slice(1).map((star, i) => [i, i + 1]);
    lineList.push([starCount - 1, 3]);
    lineList.forEach(([from, to]) => {
        const [x1, y1] = DIPPER_STAR_LIST[from];
        const [x2, y2] = DIPPER_STAR_LIST[to];
        const isLit = Math.max(from, to) < litCount;
        svg.append(createSvgElement('line', {x1, y1, x2, y2, class: isLit ? 'dipper-line lit' : 'dipper-line'}));
    });

    // 2. 별
    DIPPER_STAR_LIST.forEach(([cx, cy], i) => {
        const isLit = i < litCount;
        svg.append(createSvgElement('circle', {cx, cy, r: isLit ? 14 : 9, class: isLit ? 'dipper-star lit' : 'dipper-star'}));
    });

    // 3. 점수와 등급
    const scoreText = createSvgElement('text', {x: 130, y: 212, class: 'dipper-score'}, score);
    scoreText.append(createSvgElement('tspan', {class: 'dipper-unit'}, '점'));
    svg.append(scoreText, createSvgElement('text', {x: 130, y: 252, class: `dipper-grade ${grade.color}`}, grade.name));
    return svg;
}

function createSvgElement(name, attributes, text = '') {
    const element = document.createElementNS('http://www.w3.org/2000/svg', name);
    Object.entries(attributes).forEach(([key, value]) => element.setAttribute(key, value));
    element.textContent = text;
    return element;
}

function formatDust(value, limitList) {
    if (value === null) {
        return '-';
    }
    const index = limitList.findIndex(limit => value <= limit);
    const grade = DUST_GRADE_LIST[index === -1 ? limitList.length : index];
    return `${value}㎍/㎥ (${grade})`;
}

function createObservationRow(label, text) {
    const row = document.createElement('div');
    row.className = 'observation-index-row';

    const name = document.createElement('span');
    name.textContent = label;

    const value = document.createElement('strong');
    value.textContent = text;

    row.append(name, value);
    return row;
}

function createObservationText(text) {
    const element = document.createElement('p');
    element.className = 'observation-index-text';
    element.textContent = text;
    return element;
}
