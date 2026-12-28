// 작성자 : 박도영, 작성일 : 2026-12-21
// SCR-02 회원가입
// BE : POST /api/users  { email, password, nickname }
//      성공 201 → { userId, email, nickname }
//      실패 → { code, message }  (1000 입력값, 1001 이메일 중복, 1002 닉네임 중복, 1020 이메일 미인증)
//      POST /api/email-verifications          { email }        인증 코드 발송 → 204
//      POST /api/email-verifications/confirm  { email, code }  인증 코드 확인 → 204
// 입력 규칙은 BE AuthRegisterRequest 와 같게 맞춤 (화면에서 먼저 막고, 최종 검증은 서버)

(() => {
    const form = document.getElementById("signupForm");
    const inputs = {
        email: document.getElementById("email"),
        password: document.getElementById("password"),
        passwordConfirm: document.getElementById("passwordConfirm"),
        nickname: document.getElementById("nickname")
    };
    const agreeAll = document.getElementById("agreeAll");
    const agreeRequired = [...document.querySelectorAll(".agree-required")];
    const signupBtn = document.getElementById("signupBtn");
    const signupError = document.getElementById("signupError");

    // ② 이메일 인증
    const CODE_VALID_SECONDS = 5 * 60;  // BE EmailVerificationService 의 CODE_VALID_MINUTES 와 같게 맞춤
    const sendCodeBtn = document.getElementById("sendCodeBtn");
    const codeField = document.getElementById("emailCodeField");
    const codeInput = document.getElementById("emailCode");
    const codeTimer = document.getElementById("emailCodeTimer");
    const confirmCodeBtn = document.getElementById("confirmCodeBtn");
    let sentEmail = null;       // 코드를 보낸 이메일
    let verifiedEmail = null;   // 인증을 마친 이메일
    let timerId = null;

    // BE 규칙과 동일 : 이메일 형식·100자, 비밀번호 영문+숫자 8~72자, 닉네임 2~12자
    const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;

    // 각 입력칸 검사 : 문제 없으면 "" , 있으면 안내 문구
    const RULES = {
        email(value) {
            const email = value.trim();
            if (!email) return "이메일을 입력해주세요.";
            if (email.length > 100) return "이메일은 100자 이하로 입력해주세요.";
            if (!EMAIL_REGEX.test(email)) return "이메일 형식이 올바르지 않습니다.";
            return "";
        },
        password(value) {
            if (!value) return "비밀번호를 입력해주세요.";
            if (!PASSWORD_REGEX.test(value)) return "비밀번호는 영문과 숫자를 포함해 8자 이상이어야 합니다.";
            return "";
        },
        passwordConfirm(value) {
            if (!value) return "비밀번호를 한 번 더 입력해주세요.";
            if (value !== inputs.password.value) return "비밀번호가 일치하지 않습니다.";
            return "";
        },
        nickname(value) {
            const nickname = value.trim();
            if (!nickname) return "닉네임을 입력해주세요.";
            if (nickname.length < 2 || nickname.length > 12) return "닉네임은 2~12자로 입력해주세요.";
            return "";
        }
    };

    // 서버 에러코드 → 메시지를 띄울 입력칸
    const ERROR_FIELD = {
        1001: "email",
        1002: "nickname"
    };
    const ERROR_MESSAGES = {
        1001: "이미 가입된 이메일입니다. 다른 이메일을 입력하거나 로그인해 주세요.",
        1002: "이미 사용 중인 닉네임입니다. 다른 닉네임을 입력해 주세요."
    };

    // 서버에서 중복으로 거절된 값 (같은 값이면 버튼을 다시 막음)
    const rejected = {email: null, nickname: null};

    function isAllAgreed() {
        return agreeRequired.every(box => box.checked);
    }

    function isFormValid() {
        const fieldsOk = Object.keys(RULES).every(key => RULES[key](inputs[key].value) === "");
        const notRejected = inputs.email.value.trim() !== rejected.email
            && inputs.nickname.value.trim() !== rejected.nickname;
        const emailVerified = inputs.email.value.trim() === verifiedEmail;
        return fieldsOk && notRejected && emailVerified && isAllAgreed();
    }

    function updateSubmitButton() {
        signupBtn.disabled = !isFormValid();
    }

    function checkField(key) {
        const message = RULES[key](inputs[key].value);
        if (message) {
            FieldMsg.show(key, message);
        } else if (key === "passwordConfirm") {
            FieldMsg.show(key, "비밀번호가 일치합니다.", "success");
        } else {
            FieldMsg.clear(key);
        }
    }

    function showSignupError(message) {
        signupError.textContent = message;
        signupError.classList.toggle("hidden", !message);
    }

    // ② 이메일 인증 : 이메일을 보냈거나 인증한 주소와 다르게 고치면 처음부터 다시
    function updateSendButton() {
        const email = inputs.email.value.trim();
        sendCodeBtn.disabled = RULES.email(email) !== "" || email === verifiedEmail;
    }

    function resetVerification() {
        clearInterval(timerId);
        sentEmail = null;
        verifiedEmail = null;
        codeInput.value = "";
        codeTimer.textContent = "";
        codeField.classList.add("hidden");
        sendCodeBtn.textContent = "인증 메일 받기";
        FieldMsg.clear("emailCode");
    }

    function startTimer() {
        const endAt = Date.now() + CODE_VALID_SECONDS * 1000;

        function tick() {
            const left = Math.max(0, Math.ceil((endAt - Date.now()) / 1000));
            codeTimer.textContent = `${Math.floor(left / 60)}:${String(left % 60).padStart(2, "0")}`;
            if (left === 0) {
                clearInterval(timerId);
                confirmCodeBtn.disabled = true;
                FieldMsg.show("emailCode", "인증 코드가 만료되었습니다. 재전송해 주세요.");
            }
        }

        clearInterval(timerId);
        timerId = setInterval(tick, 1000);
        tick();
    }

    async function sendCode() {
        const email = inputs.email.value.trim();
        sendCodeBtn.disabled = true;
        sendCodeBtn.textContent = "보내는 중...";
        inputs.email.readOnly = true;   // 보내는 동안 주소가 바뀌지 않게 막음
        try {
            await Api.post("/api/email-verifications", {email});
            sentEmail = email;
            codeInput.value = "";
            codeInput.disabled = false;
            confirmCodeBtn.disabled = false;
            codeField.classList.remove("hidden");
            FieldMsg.clear("email");
            FieldMsg.show("emailCode", "인증 메일을 보냈습니다. 메일이 없으면 스팸함도 확인해 주세요.", "");
            startTimer();
            codeInput.focus();
        } catch (err) {
            if (err.code === 1001) {
                rejected.email = email;
            }
            FieldMsg.show("email", ERROR_MESSAGES[err.code] || err.message);
        } finally {
            inputs.email.readOnly = false;
            sendCodeBtn.textContent = sentEmail ? "재전송" : "인증 메일 받기";
            updateSendButton();
        }
    }

    async function confirmCode() {
        const email = sentEmail;
        const code = codeInput.value.trim();
        if (!/^\d{6}$/.test(code)) {
            FieldMsg.show("emailCode", "인증 코드는 숫자 6자리입니다.");
            return;
        }

        confirmCodeBtn.disabled = true;
        try {
            await Api.post("/api/email-verifications/confirm", {email, code});
            if (email !== sentEmail) {
                return;     // 확인하는 사이에 이메일을 고친 경우
            }
            clearInterval(timerId);
            verifiedEmail = email;
            codeTimer.textContent = "";
            codeInput.disabled = true;
            FieldMsg.show("emailCode", "이메일 인증이 완료되었습니다.", "success");
            updateSendButton();
            updateSubmitButton();
        } catch (err) {
            if (email === sentEmail) {
                FieldMsg.show("emailCode", err.message);
                confirmCodeBtn.disabled = false;
            }
        }
    }

    sendCodeBtn.addEventListener("click", sendCode);
    confirmCodeBtn.addEventListener("click", confirmCode);
    codeInput.addEventListener("keydown", (e) => {
        if (e.key === "Enter") {
            e.preventDefault();     // 가입 요청 대신 코드 확인
            if (!confirmCodeBtn.disabled) {
                confirmCode();
            }
        }
    });
    inputs.email.addEventListener("input", () => {
        if (sentEmail && inputs.email.value.trim() !== sentEmail) {
            resetVerification();
        }
        updateSendButton();
    });

    // 입력 중에는 버튼 상태만, 칸을 벗어날 때(blur) 안내 문구 표시
    Object.keys(inputs).forEach(key => {
        const input = inputs[key];
        input.addEventListener("input", () => {
            if (input.classList.contains("is-invalid")) {
                checkField(key);    // 이미 오류가 보이는 칸은 고치는 즉시 갱신
            }
            if (key === "password" && inputs.passwordConfirm.value) {
                checkField("passwordConfirm");
            }
            showSignupError("");
            updateSubmitButton();
        });
        input.addEventListener("blur", () => {
            if (input.value) {
                checkField(key);
            }
        });
    });

    // ⑤ 전체 동의 ↔ 개별 동의 연동
    agreeAll.addEventListener("change", () => {
        agreeRequired.forEach(box => box.checked = agreeAll.checked);
        updateSubmitButton();
    });
    agreeRequired.forEach(box => box.addEventListener("change", () => {
        agreeAll.checked = isAllAgreed();
        updateSubmitButton();
    }));

    // 이용약관 · 개인정보 모달 열기 · 닫기
    ["terms", "privacy"].forEach(name => {
        const dialog = document.getElementById(`${name}Dialog`);
        document.getElementById(`${name}OpenBtn`).addEventListener("click", () => dialog.showModal());
        document.getElementById(`${name}CloseBtn`).addEventListener("click", () => dialog.close());
    });

    // ⑥ 가입하기
    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        Object.keys(inputs).forEach(checkField);
        if (!isFormValid()) {
            updateSubmitButton();
            return;
        }

        const body = {
            email: inputs.email.value.trim(),
            password: inputs.password.value,
            nickname: inputs.nickname.value.trim()
        };

        signupBtn.disabled = true;
        signupBtn.textContent = "가입 중...";
        try {
            await Api.post("/api/users", body);
            location.replace("/login?registered");
        } catch (err) {
            const field = ERROR_FIELD[err.code];
            const message = ERROR_MESSAGES[err.code] || err.message;
            if (field) {
                rejected[field] = body[field];
                FieldMsg.show(field, message);
                inputs[field].focus();
            } else if (err.code === 1020) {
                // 인증 후 30분이 지나 만료된 경우
                resetVerification();
                updateSendButton();
                FieldMsg.show("email", "이메일 인증이 만료되었습니다. 다시 인증해 주세요.");
            } else {
                showSignupError(message);
            }
            signupBtn.textContent = "가입하기";
            updateSubmitButton();
        }
    });

    inputs.email.focus();
})();
