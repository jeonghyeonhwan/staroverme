// 작성자 : 박도영, 작성일 : 2026-12-21
// SCR-02 회원가입
// BE : POST /api/users  { email, password, nickname }
//      성공 201 → { userId, email, nickname }
//      실패 → { code, message }  (1000 입력값, 1001 이메일 중복, 1002 닉네임 중복)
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
        return fieldsOk && notRejected && isAllAgreed();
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
            } else {
                showSignupError(message);
            }
            signupBtn.textContent = "가입하기";
            updateSubmitButton();
        }
    });

    inputs.email.focus();
})();
