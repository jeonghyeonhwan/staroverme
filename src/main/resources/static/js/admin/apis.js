// 작성일 : 2026-12-29
// API 관리 : 실행 버튼을 누르면 그 줄의 data-url 로 POST 요청
(() => {
    document.getElementById("apiBody").addEventListener("click", async (e) => {
        const button = e.target.closest("button");
        if (!button) {
            return;
        }
        const row = button.closest("tr");
        const result = row.querySelector("[role=status]");

        button.disabled = true;     // 중복 실행 방지
        result.textContent = "실행 중...";
        const start = Date.now();
        try {
            await Api.post(row.dataset.url);
            const seconds = ((Date.now() - start) / 1000).toFixed(1);
            result.textContent = `성공 (${new Date().toLocaleTimeString("ko-KR")}, ${seconds}초)`;
        } catch (err) {
            result.textContent = "실패 : " + err.message;
        } finally {
            button.disabled = false;
        }
    });

    // 사이드바 배지 : 아직 처리하지 않은(접수) 신고 건수
    async function loadPendingCount() {
        try {
            const data = await Api.get("/api/admin/reports?status=PENDING&size=1");
            const count = data.pagination.totalElements;
            const pendingBadge = document.getElementById("pendingBadge");
            pendingBadge.textContent = count;
            pendingBadge.hidden = count === 0;
        } catch (err) {
            console.error(err);
        }
    }

    loadPendingCount();
})();
