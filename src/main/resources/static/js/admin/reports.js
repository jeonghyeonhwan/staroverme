// SCR-17 신고 게시글 관리
(() => {
    const STATUS_LABELS = { PENDING: "접수", IN_PROGRESS: "처리 중", DONE: "완료" };
    const RESULT_LABELS = { DELETE: "게시글 삭제", KEEP: "게시글 유지" };
    const MESSAGE_EXAMPLES = {
        DELETE: "신고해 주신 게시글을 확인해 삭제 조치했습니다. 감사합니다.",
        KEEP: "신고해 주신 게시글을 확인한 결과 문제가 없어 유지됩니다. 감사합니다."
    };
    const STEP_TITLES = {
        1: "신고 게시글 확인",
        2: "신고 처리 완료 · 신고자에게 안내"
    };

    // 목록 컬럼. tabs : 해당 탭에서만 표시 ("" = 전체), 없으면 모든 탭에 표시
    //          link : 값이 있으면 해당 주소로 이동하는 링크로 표시
    //          sort : 제목을 눌러 정렬할 때 BE 에 보내는 필드 이름 (PostReportEntity 기준), 없으면 정렬 불가
    const COLUMNS = [
        {title: "신고 번호", text: r => r.reportId ?? "-", sort: "reportId"},
        {title: "대상 게시글", text: postLabel, link: postLink, sort: "post.title"},
        {title: "신고 사유", text: r => r.reason ?? "-", className: "table__reason", sort: "reason"},
        {title: "신고자", text: reporterLabel, sort: "reporter.nickname"},
        {title: "신고일", text: r => formatDate(r.reportedAt), sort: "reportedAt"},
        {title: "처리일", text: r => formatDate(r.processedAt), tabs: ["", "DONE"], sort: "processedAt"},
        {title: "처리 상태", text: r => STATUS_LABELS[r.status] ?? "-", statusColor: true, sort: "status"}
    ];
    const DEFAULT_SORT = {field: "reportId", direction: "desc"};  // BE 기본 정렬과 동일 (최신 신고 먼저)

    const tabs = document.querySelectorAll(".tab");
    const reportHead = document.getElementById("reportHead");
    const reportBody = document.getElementById("reportBody");
    const listMsg = document.getElementById("listMsg");
    const paging = document.getElementById("paging");
    const sizeButtons = document.querySelectorAll("[data-size]");
    const pendingBadge = document.getElementById("pendingBadge");

    const modal = document.getElementById("reportModal");
    const postPreview = document.getElementById("postPreview");
    const postPreviewMsg = document.getElementById("postPreviewMsg");
    const noticeForm = document.getElementById("noticeForm");
    const noticeMessage = document.getElementById("noticeMessage");
    const noticeError = document.getElementById("noticeError");

    let currentStatus = "";     // 선택한 탭 ("" = 전체)
    let currentSort = DEFAULT_SORT;
    let currentSize = 10;       // 한 페이지에 표시할 개수
    let reportList = [];        // 현재 페이지의 신고 목록
    let selectedReport = null;  // 모달에서 처리 중인 신고
    let selectedResult = null;  // 모달에서 선택한 처리 결과 (DELETE / KEEP)
    let requestNo = 0;          // 탭을 빠르게 바꿀 때 늦게 온 이전 응답 무시용
    let previewNo = 0;          // 다른 신고를 열었을 때 늦게 온 이전 게시글 무시용

    // 게시글 제목 (제목이 없으면 번호로 표시)
    function postLabel(report) {
        return report.postTitle ?? "게시글 #" + report.post;
    }

    // 게시글 상세 화면 주소
    function postLink(report) {
        return report.post ? "/posts/" + report.post : null;
    }

    // 신고자 닉네임 (닉네임이 없으면 번호로 표시)
    function reporterLabel(report) {
        return report.reporterNickname ?? "회원 #" + report.reporterId;
    }

    // "2026-12-10T09:00:00" → "2026.12.10"
    function formatDate(dateTime) {
        return dateTime ? dateTime.slice(0, 10).replaceAll("-", ".") : "-";
    }

    /* ---------- 목록 ---------- */

    async function fetchReports(status, params) {
        const query = new URLSearchParams(params);
        if (status) {
            query.set("status", status);
        }
        const response = await fetch("/api/admin/reports?" + query);
        if (!response.ok) {
            throw new Error("신고 목록 조회 실패 : " + response.status);
        }
        return response.json();
    }

    // 정렬 요청값 : sort=필드,방향. 값이 같은 신고는 신고 번호순으로 고정해 페이지 간 중복·누락 방지
    function sortParams() {
        const {field, direction} = currentSort;
        const params = [["sort", field + "," + direction]];
        if (field !== DEFAULT_SORT.field) {
            params.push(["sort", DEFAULT_SORT.field + "," + DEFAULT_SORT.direction]);
        }
        return params;
    }

    async function loadReports(page) {
        const no = ++requestNo;
        try {
            const data = await fetchReports(currentStatus, [["page", page], ["size", currentSize], ...sortParams()]);
            if (no !== requestNo) {
                return;
            }
            reportList = data.postReportList;
            renderTable();
            renderPaging(data.pagination);
            showListMsg(reportList.length === 0 ? "신고 내역이 없습니다." : "");
        } catch (err) {
            if (no !== requestNo) {
                return;
            }
            console.error(err);
            reportList = [];
            renderTable();
            paging.replaceChildren();
            showListMsg("신고 목록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    // 탭 옆 건수 : 상태별 totalElements 사용
    function loadCounts() {
        tabs.forEach(async (tab) => {
            try {
                const data = await fetchReports(tab.dataset.status, { size: 1 });
                const count = data.pagination.totalElements;
                tab.querySelector("span").textContent = count;
                if (tab.dataset.status === "PENDING") {
                    pendingBadge.textContent = count;
                    pendingBadge.hidden = count === 0;
                }
            } catch (err) {
                console.error(err);
            }
        });
    }

    function showListMsg(message) {
        listMsg.textContent = message;
        listMsg.hidden = !message;
    }

    function visibleColumns() {
        return COLUMNS.filter(column => !column.tabs || column.tabs.includes(currentStatus));
    }

    // 정렬 가능한 제목은 버튼으로 표시. 같은 제목을 다시 누르면 방향 전환
    function createHeadCell(column) {
        const th = document.createElement("th");
        if (!column.sort) {
            th.textContent = column.title;
            return th;
        }
        const active = column.sort === currentSort.field;
        const ascending = currentSort.direction === "asc";
        const button = document.createElement("button");
        button.type = "button";
        button.className = "sort" + (active ? " sort--active" : "");
        button.dataset.field = column.sort;
        const arrow = document.createElement("span");
        arrow.setAttribute("aria-hidden", "true");
        arrow.textContent = !active ? "↕" : ascending ? "▲" : "▼";
        button.append(column.title, arrow);
        button.addEventListener("click", () => changeSort(column.sort));
        if (active) {
            th.setAttribute("aria-sort", ascending ? "ascending" : "descending");
        }
        th.append(button);
        return th;
    }

    async function changeSort(field) {
        const direction = field === currentSort.field && currentSort.direction === "desc" ? "asc" : "desc";
        currentSort = {field, direction};
        await loadReports(0);
        // 제목을 다시 그리면 포커스가 사라지므로 누른 제목으로 복원 (키보드 사용)
        reportHead.querySelector(`[data-field="${field}"]`)?.focus();
    }

    function renderTable() {
        const columns = visibleColumns();

        const headCells = columns.map(createHeadCell);
        reportHead.replaceChildren(...headCells, document.createElement("td")); // 버튼 열은 제목 없음

        reportBody.replaceChildren(...reportList.flatMap(report => {
            const tr = document.createElement("tr");
            columns.forEach(column => {
                const td = tr.insertCell();
                const href = column.link?.(report);
                if (href) {
                    // 게시글은 새 탭으로 열어 목록 화면 유지
                    const a = document.createElement("a");
                    a.href = href;
                    a.target = "_blank";
                    a.rel = "noopener";
                    a.textContent = column.text(report);
                    td.append(a);
                } else {
                    td.textContent = column.text(report);
                }
                if (column.className) {
                    td.className = column.className;
                }
                if (column.statusColor) {
                    td.className = "status--" + report.status;
                }
            });

            const processButton = createRowButton("처리하기");
            processButton.disabled = report.status === "DONE";
            processButton.addEventListener("click", () => openModal(report));

            // 처리 상세 내용 : 완료된 신고만 확인 가능. 누르면 바로 아래 줄에 펼침/접기
            const detailRow = createDetailRow(report, columns.length + 1);
            const detailButton = createRowButton("처리 상세 내용");
            detailButton.disabled = report.status !== "DONE";
            detailButton.setAttribute("aria-expanded", "false");
            detailButton.addEventListener("click", () => {
                detailRow.hidden = !detailRow.hidden;
                detailButton.setAttribute("aria-expanded", String(!detailRow.hidden));
            });

            const buttonCell = tr.insertCell();
            buttonCell.className = "table__btns";
            buttonCell.append(processButton, detailButton);
            return [tr, detailRow];
        }));
    }

    function createRowButton(text) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "btn btn--sm";
        button.textContent = text;
        return button;
    }

    // 처리 결과(result), 안내 메시지(message)는 신고 목록 응답 값 사용
    function createDetailRow(report, colSpan) {
        const tr = document.createElement("tr");
        tr.className = "detail";
        tr.hidden = true;
        const td = tr.insertCell();
        td.colSpan = colSpan;

        const title = document.createElement("strong");
        title.textContent = "신고자에게 보낸 처리 내용";
        td.append(
            title,
            createDetailItem("처리 결과", RESULT_LABELS[report.result]),
            createDetailItem("안내 메시지", report.message)
        );
        return tr;
    }

    function createDetailItem(label, value) {
        const p = document.createElement("p");
        const name = document.createElement("span");
        name.className = "detail__label";
        name.textContent = label;
        const text = document.createElement("span");
        text.textContent = value || "정보 없음";
        p.append(name, text);
        return p;
    }

    function renderPaging({ page, totalPage }) {
        paging.replaceChildren(...Array.from({ length: totalPage }, (_, i) => {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "btn btn--sm" + (i === page ? " btn--primary" : "");
            button.textContent = i + 1;
            button.addEventListener("click", () => loadReports(i));
            return button;
        }));
    }

    // 표시 개수가 바뀌면 페이지 구성이 달라지므로 첫 페이지부터 다시 조회
    sizeButtons.forEach(button => button.addEventListener("click", () => {
        currentSize = Number(button.dataset.size);
        sizeButtons.forEach(other => {
            const active = other === button;
            other.classList.toggle("btn--primary", active);
            other.setAttribute("aria-pressed", String(active));
        });
        loadReports(0);
    }));

    function selectTab(status) {
        currentStatus = status;
        // 정렬 중인 컬럼이 없는 탭으로 이동하면 기본 정렬로 변경 (예: 처리일)
        if (!visibleColumns().some(column => column.sort === currentSort.field)) {
            currentSort = DEFAULT_SORT;
        }
        tabs.forEach(tab => {
            const active = tab.dataset.status === status;
            tab.classList.toggle("tab--active", active);
            tab.setAttribute("aria-pressed", active);
        });
        loadReports(0);
    }

    /* ---------- 처리 모달 ---------- */

    function showStep(step) {
        document.getElementById("modalTitle").textContent = STEP_TITLES[step];
        modal.querySelectorAll("[data-step]").forEach(el => {
            el.hidden = el.dataset.step !== String(step);
        });
        modal.classList.toggle("modal--wide", step === 1);  // 게시글 보는 화면만 크게
    }

    // 게시글 상세 화면(/posts/{id})을 그대로 표시. 게시글 화면이 바뀌면 여기에도 자동 반영
    // 서버가 iframe 직접 접속을 막고 있어(X-Frame-Options: DENY) HTML 을 받아서 넣음
    async function loadPostPreview(report) {
        const no = ++previewNo;
        postPreview.srcdoc = "";
        postPreviewMsg.textContent = "게시글을 불러오는 중입니다.";
        postPreviewMsg.hidden = false;
        try {
            const url = postLink(report);
            // 삭제된 게시글 등은 게시글 에러 화면이 오므로 응답 상태와 관계없이 표시
            const response = await fetch(url);
            const page = new DOMParser().parseFromString(await response.text(), "text/html");
            if (no !== previewNo) {
                return;
            }
            // 게시글 안의 링크는 새 탭으로 열어 처리 중인 모달 유지
            const base = page.createElement("base");
            base.href = url;
            base.target = "_blank";
            page.head.prepend(base);
            postPreview.srcdoc = "<!DOCTYPE html>" + page.documentElement.outerHTML;
            postPreviewMsg.hidden = true;
        } catch (err) {
            if (no !== previewNo) {
                return;
            }
            console.error(err);
            postPreviewMsg.textContent = "게시글을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
        }
    }

    function openModal(report) {
        selectedReport = report;
        document.getElementById("modalTarget").textContent =
            "대상 게시글: " + postLabel(report) + " · 신고자: " + reporterLabel(report);
        document.getElementById("modalReason").textContent = report.reason ?? "-";
        noticeForm.reset();
        noticeError.hidden = true;
        showStep(1);
        modal.showModal();
        loadPostPreview(report);

        // 게시글을 확인하면 '접수' → '처리 중'
        if (report.status === "PENDING") {
            startReport(report);
        }
    }

    // 처리 상태 변경 API : 저장에 성공했을 때만 화면에 반영
    async function startReport(report) {
        try {
            const response = await fetch("/api/admin/reports/" + report.reportId + "/view", { method: "POST" });
            if (!response.ok) {
                throw new Error("처리 상태 변경 실패 : " + response.status);
            }
            report.status = "IN_PROGRESS";
            renderTable();
            loadCounts();
        } catch (err) {
            console.error(err);
        }
    }

    function selectResult(result) {
        selectedResult = result;
        document.getElementById("modalResult").textContent = "현재 '" + RESULT_LABELS[result] + "' 처리를 선택했습니다.";
        noticeMessage.placeholder = MESSAGE_EXAMPLES[result];
        noticeError.hidden = true;
    }

    document.getElementById("backBtn").addEventListener("click", () => showStep(1));

    modal.querySelectorAll("[data-result]").forEach(button => {
        button.addEventListener("click", () => {
            selectResult(button.dataset.result);
            showStep(2);
            noticeMessage.focus();
        });
    });

    modal.querySelectorAll("[data-close]").forEach(button => {
        button.addEventListener("click", () => modal.close());
    });

    const EMPTY_MESSAGE_ERROR = noticeError.textContent;  // "안내 메시지를 입력해 주세요."

    function showNoticeError(message) {
        noticeError.textContent = message;
        noticeError.hidden = false;
    }

    noticeMessage.addEventListener("input", () => {
        noticeError.hidden = true;
    });

    // 신고 처리 API : 처리 결과(DELETE / KEEP)와 안내 메시지 전송
    async function processReport(report, result, message) {
        const response = await fetch("/api/admin/reports/" + report.reportId + "/process", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ postId: report.post, result, message })
        });
        if (!response.ok) {
            throw new Error("신고 처리 실패 : " + response.status);
        }
    }

    noticeForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const message = noticeMessage.value.trim();
        if (!message) {
            showNoticeError(EMPTY_MESSAGE_ERROR);
            noticeMessage.focus();
            return;
        }

        const submitButton = noticeForm.querySelector("[type=submit]");
        if (submitButton) {
            submitButton.disabled = true;   // 중복 전송 방지
        }
        try {
            await processReport(selectedReport, selectedResult, message);
            modal.close();
            // 서버 기준으로 목록과 탭 건수 다시 조회
            loadReports(0);
            loadCounts();
        } catch (err) {
            console.error(err);
            showNoticeError("신고 처리에 실패했습니다. 잠시 후 다시 시도해 주세요.");
        } finally {
            if (submitButton) {
                submitButton.disabled = false;
            }
        }
    });

    /* ---------- 시작 ---------- */

    tabs.forEach(tab => tab.addEventListener("click", () => selectTab(tab.dataset.status)));
    selectTab("");
    loadCounts();
})();
