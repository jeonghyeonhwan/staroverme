// 작성자 : 정몽현, 작성일 : 2026-12-24
const MAP_TIMEOUT_MS = 10_000;

function mapErrorMessage(error) {
    // 열람 권한 안내는 오류 번호 없이 문구만 표시
    if (error?.code === 1705) {
        return error.message;
    }
    return Number.isInteger(error?.code) && error.code >= 1000
        ? `[${error.code}] ${error.message}`
        : '[1714] 지도 요청에 실패했습니다. 잠시 후 다시 시도해 주세요.';
}

async function mapRequest(url, options = {}) {
    const response = await fetch(url, {...options, signal: AbortSignal.timeout(MAP_TIMEOUT_MS)});
    if (response.status === 401) {
        window.location.replace('/login?redirect=' + encodeURIComponent(location.pathname));
    }
    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw Object.assign(new Error(error.message || '지도 요청에 실패했습니다.'), {code: error.code});
    }
    return response.status === 204 ? null : response.json();
}

async function loadKakaoMap() {
    const {kakaoJavascriptKey} = await mapRequest('/api/map/config');
    if (!kakaoJavascriptKey) {
        throw Object.assign(new Error('지도 설정을 불러올 수 없습니다.'), {code: 1709});
    }
    return new Promise((resolve, reject) => {
        const script = document.createElement('script');
        script.src = 'https://dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey='
            + encodeURIComponent(kakaoJavascriptKey);

        // SDK 파일 다운로드부터 지도 초기화 준비까지 10초로 제한
        const timer = setTimeout(() => {
            finish(1713, '카카오맵 응답 시간이 초과되었습니다. 잠시 후 다시 시도해 주세요.');
        }, MAP_TIMEOUT_MS);

        function finish(code, message) {
            clearTimeout(timer);
            script.onload = script.onerror = null;
            if (code) {
                script.remove();
                reject(Object.assign(new Error(message), {code}));
            } else {
                resolve();
            }
        }

        const fail = () => finish(1712, '카카오맵을 불러오지 못했습니다.');
        script.onerror = fail;
        script.onload = () => {
            try {
                window.kakao.maps.load(() => finish());
            } catch {
                fail();
            }
        };
        document.head.appendChild(script);
    });
}
