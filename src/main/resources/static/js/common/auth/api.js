// 작성자 : 박도영, 작성일 : 2026-12-21
// 공통 API 호출 모듈
// - 인증 토큰은 HttpOnly 쿠키(accessToken)라 JS 에서 직접 다루지 않음. 같은 도메인 요청이면 브라우저가 자동 전송
// - BE 에러 응답 형식 { code, message } 을 ApiError 로 바꿔 throw → 화면에서 code 별로 처리

class ApiError extends Error {
    constructor(status, code, message) {
        super(message);
        this.status = status;   // HTTP 상태 코드 (400, 401, 409 ...)
        this.code = code;       // BE ErrorCode 의 code (1001 ...), 없으면 null
    }
}

const Api = (() => {
    // CSRF 를 켜면 layout.html 의 meta 에 토큰이 채워짐 → 있을 때만 헤더에 추가
    function csrfHeaders() {
        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;
        return token && header ? {[header]: token} : {};
    }

    async function request(url, {method = "GET", body} = {}) {
        const options = {
            method,
            credentials: "same-origin",
            headers: {"Accept": "application/json", ...csrfHeaders()}
        };
        if (body !== undefined) {
            options.headers["Content-Type"] = "application/json";
            options.body = JSON.stringify(body);
        }

        let res;
        try {
            res = await fetch(url, options);
        } catch (e) {
            throw new ApiError(0, null, "서버에 연결할 수 없습니다. 잠시 후 다시 시도해주세요.");
        }

        const isJson = (res.headers.get("content-type") || "").includes("json");
        const data = isJson ? await res.json().catch(() => null) : null;

        if (!res.ok) {
            const message = data?.message || `요청에 실패했습니다. (${res.status})`;
            throw new ApiError(res.status, data?.code ?? null, message);
        }
        return data;
    }

    return {
        get: (url) => request(url),
        post: (url, body) => request(url, {method: "POST", body}),
        put: (url, body) => request(url, {method: "PUT", body}),
        patch: (url, body) => request(url, {method: "PATCH", body}),
        delete: (url) => request(url, {method: "DELETE"})
    };
})();

// 입력칸 아래 메시지 표시 도우미 (type: "error" | "success" | "")
const FieldMsg = {
    show(inputId, message, type = "error") {
        const input = document.getElementById(inputId);
        const msg = document.getElementById(inputId + "Msg");
        if (input) {
            input.classList.toggle("is-invalid", type === "error");
        }
        if (msg) {
            msg.textContent = message;
            msg.classList.toggle("is-error", type === "error");
            msg.classList.toggle("is-success", type === "success");
        }
    },
    clear(inputId) {
        this.show(inputId, "", "");
    }
};
