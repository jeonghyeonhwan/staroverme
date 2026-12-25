// 작성자 : 조성식, 작성일 : 2026-12-25
// SCR-14 결제 내역·구독 관리
// 전체를 (() => { ... })() 로 감싸는 이유 : 여기서 만든 변수가 다른 JS 파일과 이름이 겹치지 않게 함
(() => {
    // 사용하는 API
    // - 내 정보   : GET /api/users/me            → { role, ... }
    // - 내 구독   : GET /api/subscriptions/me    → { subscribed, autoRenewal, startedAt, expiresAt, nextPaymentDate }
    // - 결제 내역 : GET /api/payments/me         → [{ amount, method, status, requestedAt, paidAt, periodStart, periodEnd, ... }]
    const PAGE_SIZE = 10;    // 한 페이지에 보여 줄 결제 건수

    // 서버가 보내는 값 → 화면에 보여 줄 말
    const ROLE_NAMES = {FREE: "무료회원", PREMIUM: "유료회원", ADMIN: "관리자"};
    const METHOD_NAMES = {CARD: "카드"};
    const STATUS_NAMES = {DONE: "결제 완료", FAILED: "결제 실패", READY: "확인 중"};

    const subscribeLink = document.getElementById("subscribeLink");
    const paymentMessage = document.getElementById("paymentMessage");
    const paymentTable = document.getElementById("paymentTable");
    const paymentRows = document.getElementById("paymentRows");
    const paymentPaging = document.getElementById("paymentPaging");

    let payments = [];    // 서버에서 받은 결제 내역 전체

    /* ---------- 공통 ---------- */

    function setText(id, text) {
        document.getElementById(id).textContent = text;
    }

    // "2026-12-25T20:15:30" → "2026.12.25"
    function formatDate(date) {
        return date.slice(0, 10).replaceAll("-", ".");
    }

    // "2026-12-25T20:15:30" → "2026.12.25 20:15"
    function formatDateTime(dateTime) {
        return formatDate(dateTime) + " " + dateTime.slice(11, 16);
    }

    // 하루 전 날짜 : "2027-01-25T20:15:30" → "2027-01-24"
    function previousDay(dateTime) {
        const [year, month, day] = dateTime.slice(0, 10).split("-").map(Number);
        // 날짜 계산만 하므로 시간대의 영향을 받지 않게 UTC로 계산 (month는 0부터 시작해서 1을 뺌)
        return new Date(Date.UTC(year, month - 1, day - 1)).toISOString().slice(0, 10);
    }

    // 로그인이 풀렸으면(401) 로그인 화면으로 보냄. 로그인하면 이 화면으로 돌아옴
    function handleError(err) {
        if (err.status === 401) {
            location.href = "/login?redirect=/mypage/subscription";
            return;
        }
        console.error(err);
    }

    /* ---------- ① 현재 구독 상태 ---------- */

    async function loadRole() {
        try {
            const user = await Api.get("/api/users/me");
            setText("roleName", ROLE_NAMES[user.role] ?? "-");
        } catch (err) {
            handleError(err);
        }
    }

    async function loadSubscription() {
        try {
            const subscription = await Api.get("/api/subscriptions/me");

            if (!subscription.subscribed) {
                subscribeLink.hidden = false;    // 나머지 칸은 "-" 그대로 둠
                return;
            }

            // 만료일은 다음 결제를 하는 날이라서, 이용 마지막 날은 그 전날
            const lastDay = previousDay(subscription.expiresAt);
            setText("usagePeriod", `${formatDate(subscription.startedAt)} ~ ${formatDate(lastDay)}`);
            setText("autoRenewal", subscription.autoRenewal ? "사용 중" : "해지됨");
            if (subscription.nextPaymentDate) {    // 해지했으면 다음 결제일이 없음(null)
                setText("nextPaymentDate", formatDate(subscription.nextPaymentDate));
            }
        } catch (err) {
            handleError(err);
        }
    }

    /* ---------- ③ 결제 내역 ---------- */

    async function loadPayments() {
        try {
            payments = await Api.get("/api/payments/me");

            if (payments.length === 0) {
                paymentMessage.textContent = "결제 내역이 없습니다.";
                return;
            }
            paymentMessage.hidden = true;
            paymentTable.hidden = false;
            showPage(1);
        } catch (err) {
            paymentMessage.textContent = "결제 내역을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
            handleError(err);
        }
    }

    // 전체 내역에서 해당 페이지에 보여 줄 것만 잘라서 표에 넣음
    // 예 : 2페이지 → 10번째부터 19번째까지 (번호는 0부터 시작)
    function showPage(page) {
        const start = (page - 1) * PAGE_SIZE;
        const rows = payments.slice(start, start + PAGE_SIZE).map(createRow);
        paymentRows.replaceChildren(...rows);    // 이전 페이지의 줄을 지우고 새 줄로 바꿈
        showPaging(page);
    }

    // 결제 한 건 → 표 한 줄
    function createRow(payment) {
        const row = document.createElement("tr");

        // 실패하면 승인 시각(paidAt)이 없으므로 요청한 시각을 보여 줌
        addCell(row, formatDateTime(payment.paidAt ?? payment.requestedAt));
        addCell(row, payment.amount.toLocaleString("ko-KR") + "원");    // 4900 → 4,900원
        addCell(row, METHOD_NAMES[payment.method] ?? payment.method);
        addCell(row, createStatusBadge(payment.status));
        addCell(row, payment.periodStart
            ? `${formatDate(payment.periodStart)} ~ ${formatDate(payment.periodEnd)}`
            : "-");
        return row;
    }

    function addCell(row, content) {
        const cell = document.createElement("td");
        cell.append(content);    // append는 글자를 태그로 바꾸지 않고 글자 그대로 넣음
        row.append(cell);
    }

    function createStatusBadge(status) {
        const badge = document.createElement("span");
        badge.className = status === "DONE" ? "post-badge dark" : "post-badge";
        badge.textContent = STATUS_NAMES[status] ?? status;
        return badge;
    }

    // 페이지 번호 버튼. 한 페이지뿐이면 보여 주지 않음
    function showPaging(currentPage) {
        const pageCount = Math.ceil(payments.length / PAGE_SIZE);    // 11건이면 1.1 → 올림해서 2페이지
        paymentPaging.hidden = pageCount <= 1;

        const buttons = [];
        for (let page = 1; page <= pageCount; page++) {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "post-button small";
            button.textContent = page;
            if (page === currentPage) {
                button.classList.add("primary");
                button.setAttribute("aria-current", "page");    // 화면을 읽어 주는 프로그램에 현재 페이지를 알림
            }
            button.addEventListener("click", () => showPage(page));
            buttons.push(button);
        }
        paymentPaging.replaceChildren(...buttons);
    }

    /* ---------- 시작 ---------- */

    // 셋을 따로 불러와서, 하나가 실패해도 나머지는 화면에 나옴
    loadRole();
    loadSubscription();
    loadPayments();
})();
