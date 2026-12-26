// 작성자 : 조성식, 작성일 : 2026-12-24
// SCR-13 구독 안내·결제
// 전체를 (() => { ... })() 로 감싸는 이유 : 여기서 만든 변수가 다른 JS 파일과 이름이 겹치지 않게 함
(() => {
    // 사용하는 API
    // - 내 구독   : GET  /api/subscriptions/me              → { subscribed, autoRenewal, expiresAt, nextPaymentDate, ... }
    // - 내 정보   : GET  /api/users/me                      → { role, ... }
    // - 고객키    : POST /api/billing-keys/customer-key     → { customerKey }
    // - 구독 결제 : POST /api/billing-keys                  { authKey, customerKey }
    const PAYMENT_RESULT_UNKNOWN = 1603;    // BE ErrorCode : 결제 결과를 알 수 없음
    const PAYMENT_CHECKING = 1608;          // BE ErrorCode : 이전 결제를 서버가 확인하는 중

    const resultText = document.getElementById("subscriptionResult");
    const freePlanStatus = document.getElementById("freePlanStatus");
    const subscribeButton = document.getElementById("subscribeButton");
    const subscriptionStatus = document.getElementById("subscriptionStatus");
    const manageLink = document.getElementById("manageLink");

    let loggedIn = false;    // 로그인했는지 (내 구독을 조회하면서 확인)

    /* ---------- 화면 표시 ---------- */

    // textContent : 받은 글자를 HTML이 아니라 "글자 그대로" 넣음 → 주소창으로 들어온 값에 태그가 있어도 실행되지 않음
    function showResult(message) {
        resultText.textContent = message;
        resultText.hidden = false;
    }

    // "2027-01-24T14:33:26" → "2027.01.24"
    function formatDate(dateTime) {
        return dateTime.slice(0, 10).replaceAll("-", ".");
    }

    // 하루 전 날짜 : "2027-01-25T20:15:30" → "2027-01-24"
    function previousDay(dateTime) {
        const [year, month, day] = dateTime.slice(0, 10).split("-").map(Number);
        // 날짜 계산만 하므로 시간대의 영향을 받지 않게 UTC로 계산 (month는 0부터 시작해서 1을 뺌)
        return new Date(Date.UTC(year, month - 1, day - 1)).toISOString().slice(0, 10);
    }

    // 로그인, 구독 상태에 맞는 버튼과 안내를 보여 줌
    async function loadSubscription() {
        try {
            const subscription = await Api.get("/api/subscriptions/me");
            loggedIn = true;

            if (subscription.subscribed) {
                // 구독 중 : 버튼을 숨기고 날짜를 보여 줌
                subscriptionStatus.textContent = subscription.autoRenewal
                    ? `구독 중 · 다음 결제일 ${formatDate(subscription.nextPaymentDate)}`
                    : `해지 완료 · ${formatDate(previousDay(subscription.expiresAt))}까지 이용 가능`;
                subscriptionStatus.hidden = false;
                if (!subscription.autoRenewal) {
                    manageLink.textContent = "구독 다시 시작하기";    // 누르면 구독 관리 화면에서 다시 시작
                }
                manageLink.hidden = false;
                subscribeButton.hidden = true;
                return;
            }

            // 구독하지 않은 회원 : 무료회원이면 "현재 이용 중" 표시 (관리자는 무료회원이 아니라서 제외)
            const user = await Api.get("/api/users/me");
            freePlanStatus.hidden = user.role !== "FREE";
        } catch (err) {
            if (err.status !== 401) {   // 401 = 비회원. 비회원도 볼 수 있는 화면이라 오류가 아님
                console.error(err);
            }
        }
    }

    /* ---------- 카드 등록 ---------- */

    // [구독 결제하기] 클릭 → 토스 카드 등록창 열기
    async function openCardWindow() {
        if (!loggedIn) {
            location.href = "/login?redirect=/subscription";    // 로그인하면 이 화면으로 돌아옴
            return;
        }

        subscribeButton.disabled = true;    // 두 번 누르지 못하게 막음
        try {
            // 고객키는 브라우저에서 만들지 않고 서버에서 받아 옴
            const {customerKey} = await Api.post("/api/billing-keys/customer-key");

            // 클라이언트 키는 공개해도 되는 키 (HTML의 data-client-key에 서버가 넣어 줌)
            const tossPayments = TossPayments(subscribeButton.dataset.clientKey);
            const payment = tossPayments.payment({customerKey});

            // 등록이 끝나면 토스가 아래 주소로 돌려보냄
            await payment.requestBillingAuth({
                method: "CARD",
                successUrl: location.origin + "/subscription/success",
                failUrl: location.origin + "/subscription/fail"
            });
        } catch (err) {
            showCardError(err.code, err.message);
        } finally {
            subscribeButton.disabled = false;
        }
    }

    function showCardError(code, message) {
        // 이전 결제를 확인하는 중 : 돈이 빠져나갔을 수도 있어서 "결제되지 않았습니다"를 붙이지 않음
        if (code === PAYMENT_CHECKING) {
            showResult(message);
            return;
        }
        // 회원이 직접 창을 닫은 경우
        if (code === "USER_CANCEL" || code === "PAY_PROCESS_CANCELED") {
            showResult("카드 등록을 취소했습니다. 결제되지 않았습니다.");
            return;
        }
        showResult("카드를 등록하지 못했습니다. 결제되지 않았습니다. " + (message ?? ""));
    }

    /* ---------- 결제 ---------- */

    // 카드 등록에 성공하고 돌아왔을 때 : 서버에 결제를 요청
    async function pay(authKey, customerKey) {
        subscribeButton.disabled = true;
        showResult("결제를 처리하고 있습니다. 화면을 닫지 말고 기다려 주세요.");

        try {
            await Api.post("/api/billing-keys", {authKey, customerKey});
            showResult("결제가 완료되었습니다. 지금부터 유료 기능을 이용할 수 있습니다.");
            subscribeButton.disabled = false;
        } catch (err) {
            if (isResultUnknown(err)) {
                // 돈이 빠져나갔을 수도 있으므로 버튼을 막아 둔 채로 끝냄 (두 번 결제 방지)
                showResult("결제 결과를 확인하지 못했습니다. 서버가 자동으로 확인하고 있으니 다시 결제하지 말고, 20분쯤 뒤에 결제 내역을 확인해 주세요.");
                return;
            }
            showResult(err.message);    // 결제 실패, 이미 구독 중 등 서버가 보낸 안내 문구
            subscribeButton.disabled = false;
        }
    }

    // 결제됐는지 알 수 없는 오류인지 확인
    function isResultUnknown(err) {
        return err.code === PAYMENT_RESULT_UNKNOWN
            || err.status === 0                             // 서버의 응답을 받지 못함
            || (err.status >= 500 && err.code === null);    // 서버에서 예상하지 못한 오류가 남
    }

    /* ---------- 시작 ---------- */

    async function start() {
        const path = location.pathname;
        const params = new URLSearchParams(location.search);

        // 주소를 /subscription으로 바꿈 (화면은 그대로)
        // → 새로고침해도 결제를 다시 요청하지 않고, 주소창과 방문 기록에 authKey가 남지 않음
        if (path !== "/subscription") {
            history.replaceState(null, "", "/subscription");
        }

        if (path === "/subscription/success") {
            if (params.has("authKey") && params.has("customerKey")) {
                await pay(params.get("authKey"), params.get("customerKey"));
            } else {
                showResult("카드 등록 정보가 없습니다. 다시 시도해 주세요.");
            }
        } else if (path === "/subscription/fail") {
            showCardError(params.get("code"), params.get("message"));
        }

        await loadSubscription();    // 결제가 끝난 뒤에 조회해야 바뀐 상태가 보임
    }

    subscribeButton.addEventListener("click", openCardWindow);
    start();
})();
