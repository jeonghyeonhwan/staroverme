// 작성자 : 박도영, 작성일 : 2026-12-21
// SCR-03 로그인
// BE : POST /api/login  { email, password }
//      성공 200 → accessToken 을 HttpOnly 쿠키로 받음 (body 에는 회원 정보만 있음)
//      실패 → { code, message }  (1000 입력값, 1010 미가입, 1011 비밀번호, 1012 탈퇴, 1013 정지, 1014 비정상)

(() => {
    const form = document.getElementById("loginForm");
    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("password");
    const loginBtn = document.getElementById("loginBtn");
    const loginError = document.getElementById("loginError");

    const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    // 미가입(1010)·비밀번호 불일치(1011)는 같은 문구로 → 계정 존재 여부 노출 방지 (SCR-03 오류 상태)
    const LOGIN_FAIL_MESSAGE = "이메일 또는 비밀번호가 올바르지 않습니다";
    const ERROR_MESSAGES = {
        1010: LOGIN_FAIL_MESSAGE,
        1011: LOGIN_FAIL_MESSAGE,
        1012: "탈퇴한 회원입니다. 탈퇴한 계정으로는 로그인할 수 없습니다.",
        // 1013(정지)은 BE 가 정지 사유를 담아 보낸 message 를 그대로 표시
        1014: "현재 로그인할 수 없는 계정 상태입니다. 고객센터로 문의해 주세요."
    };

    // 로그인 후 돌아갈 주소 (?redirect=/posts/3). 외부 주소로 튕기지 않도록 우리 사이트 경로만 허용
    function getRedirectPath() {
        const redirect = new URLSearchParams(location.search).get("redirect");
        const isSafe = redirect && redirect.startsWith("/") && !redirect.startsWith("//") && !redirect.startsWith("/\\");
        return isSafe ? redirect : "/";
    }

    function showLoginError(message) {
        loginError.textContent = message;
        loginError.classList.toggle("hidden", !message);
    }

    function validate() {
        let valid = true;
        const email = emailInput.value.trim();

        if (!email) {
            FieldMsg.show("email", "이메일을 입력해주세요.");
            valid = false;
        } else if (!EMAIL_REGEX.test(email)) {
            FieldMsg.show("email", "이메일 형식이 올바르지 않습니다.");
            valid = false;
        } else {
            FieldMsg.clear("email");
        }

        if (!passwordInput.value) {
            FieldMsg.show("password", "비밀번호를 입력해주세요.");
            valid = false;
        } else {
            FieldMsg.clear("password");
        }
        return valid;
    }

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        showLoginError("");
        if (!validate()) {
            return;
        }

        loginBtn.disabled = true;
        loginBtn.textContent = "로그인 중...";
        try {
            await Api.post("/api/login", {
                email: emailInput.value.trim(),
                password: passwordInput.value
            });
            location.replace(getRedirectPath());
        } catch (err) {
            showLoginError(ERROR_MESSAGES[err.code] || err.message);
            passwordInput.value = "";
            passwordInput.focus();
            loginBtn.disabled = false;
            loginBtn.textContent = "로그인";
        }
    });

    // 다시 입력하면 오류 문구 정리
    [emailInput, passwordInput].forEach(input => {
        input.addEventListener("input", () => {
            FieldMsg.clear(input.id);
            showLoginError("");
        });
    });

    emailInput.focus();
})();
