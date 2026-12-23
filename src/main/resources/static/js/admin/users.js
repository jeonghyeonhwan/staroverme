// 작성자 : 박도영, 작성일 : 2026-12-22
// SCR-16 회원 관리
(() => {
    // BE API (AdminUserApiController)
    // - 목록 : GET  /api/admin/users?keyword=&role=&status=&page=&size=
    //          → { userList: [{ userId, nickname, email, role, status, suspendReason, postCount, reportedPostCount, createdAt }], pagination }
    // - 차단 : POST /api/admin/users/{userId}/suspend     { suspendReason }  TODO BE 에서 정지 사유 저장
    // - 해제 : POST /api/admin/users/{userId}/unsuspend   TODO BE 구현 예정
    const USERS_API = "/api/admin/users";

    const ROLE_LABELS = {FREE: "무료", PREMIUM: "유료", ADMIN: "관리자"};
    const STATUS_LABELS = {ACTIVE: "정상", SUSPENDED: "정지", WITHDRAWN: "탈퇴"};
    const PAGE_BLOCK = 5;   // 한 번에 보여줄 페이지 번호 개수

    const searchForm = document.getElementById("searchForm");
    const userBody = document.getElementById("userBody");
    const userCount = document.getElementById("userCount");
    const listMsg = document.getElementById("listMsg");
    const paging = document.getElementById("paging");
    const sizeButtons = document.querySelectorAll("[data-size]");

    const modal = document.getElementById("userModal");
    const userForm = document.getElementById("userForm");
    const suspendReason = document.getElementById("suspendReason");
    const modalError = document.getElementById("modalError");
    const submitBtn = document.getElementById("submitBtn");

    let currentFilter = {};     // 검색 버튼을 눌렀을 때의 조건 (페이지 이동 시 유지)
    let currentPage = 0;
    let currentSize = 7;        // 한 페이지에 표시할 개수
    let selectedUser = null;    // 모달에서 처리 중인 회원
    let requestNo = 0;          // 늦게 온 이전 응답 무시용

    // "2026-12-10T09:00:00" → "2026.12.10"
    function formatDate(dateTime) {
        return dateTime ? dateTime.slice(0, 10).replaceAll("-", ".") : "-";
    }

    function isSuspended(user) {
        return user.status === "SUSPENDED";
    }

    /* ---------- 목록 ---------- */

    async function loadUsers(page) {
        const no = ++requestNo;
        try {
            const data = await Api.get(USERS_API + "?" + new URLSearchParams({
                ...currentFilter,
                page,
                size: currentSize
            }));
            if (no !== requestNo) {
                return;
            }
            const {userList, pagination} = data;
            // 해제 등으로 마지막 페이지가 사라진 경우 앞 페이지로 이동
            if (userList.length === 0 && page > 0 && pagination.totalPage > 0) {
                return loadUsers(pagination.totalPage - 1);
            }
            currentPage = page;
            userBody.replaceChildren(...userList.map(createRow));
            userCount.textContent = "총 " + pagination.totalElements.toLocaleString() + "명";
            renderPaging(pagination);
            showListMsg(userList.length === 0 ? "조건에 맞는 회원이 없습니다." : "");
        } catch (err) {
            if (no !== requestNo) {
                return;
            }
            // 관리자가 아니면 메인으로 이동
            if (err.status === 401 || err.status === 403) {
                location.replace("/");
                return;
            }
            console.error(err);
            userBody.replaceChildren();
            paging.replaceChildren();
            userCount.textContent = "";
            showListMsg("회원 목록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    function showListMsg(message) {
        listMsg.textContent = message;
        listMsg.hidden = !message;
    }

    function createRow(user) {
        const tr = document.createElement("tr");
        tr.insertCell().textContent = user.userId;
        const nameCell = tr.insertCell();
        nameCell.className = "table__name";
        nameCell.textContent = user.nickname ?? "-";
        [
            user.email ?? "-",
            ROLE_LABELS[user.role] ?? "-",
            user.postCount ?? "-",
            user.reportedPostCount ?? "-",
            formatDate(user.createdAt)
        ].forEach(text => tr.insertCell().textContent = text);

        const badge = document.createElement("span");
        badge.className = "badge badge--" + user.status;
        badge.textContent = STATUS_LABELS[user.status] ?? "-";
        tr.insertCell().append(badge);

        const button = document.createElement("button");
        button.type = "button";
        button.className = "btn btn--sm" + (isSuspended(user) ? "" : " btn--danger");
        button.textContent = isSuspended(user) ? "해제" : "차단";
        // 관리자 계정은 차단 불가 (본인 포함), 탈퇴 회원은 처리 대상 아님
        button.disabled = user.status === "WITHDRAWN" || (user.role === "ADMIN" && !isSuspended(user));
        button.addEventListener("click", () => openModal(user));
        tr.insertCell().append(button);
        return tr;
    }

    // 회원이 많으므로 번호는 5개씩 표시 : ‹ 6 7 8 9 10 ›
    function renderPaging({page, totalPage}) {
        const start = Math.floor(page / PAGE_BLOCK) * PAGE_BLOCK;
        const end = Math.min(start + PAGE_BLOCK, totalPage);
        const buttons = [];
        if (start > 0) {
            buttons.push(createPageButton("‹", start - 1, "이전 페이지 묶음"));
        }
        for (let i = start; i < end; i++) {
            const button = createPageButton(i + 1, i);
            if (i === page) {
                button.classList.add("btn--primary");
                button.setAttribute("aria-current", "page");
            }
            buttons.push(button);
        }
        if (end < totalPage) {
            buttons.push(createPageButton("›", end, "다음 페이지 묶음"));
        }
        paging.replaceChildren(...buttons);
    }

    function createPageButton(text, page, label) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "btn btn--sm";
        button.textContent = text;
        if (label) {
            button.setAttribute("aria-label", label);
        }
        button.addEventListener("click", () => loadUsers(page));
        return button;
    }

    // 표시 개수가 바뀌면 페이지 구성이 달라지므로 첫 페이지부터 다시 조회
    sizeButtons.forEach(button => button.addEventListener("click", () => {
        currentSize = Number(button.dataset.size);
        sizeButtons.forEach(other => {
            const active = other === button;
            other.classList.toggle("btn--primary", active);
            other.setAttribute("aria-pressed", String(active));
        });
        loadUsers(0);
    }));

    searchForm.addEventListener("submit", (e) => {
        e.preventDefault();
        // 입력하지 않은 조건은 보내지 않음 (전체 조회)
        currentFilter = {};
        new FormData(searchForm).forEach((value, name) => {
            if (value.trim()) {
                currentFilter[name] = value.trim();
            }
        });
        loadUsers(0);
    });

    /* ---------- 차단 / 해제 모달 ---------- */

    function openModal(user) {
        const suspended = isSuspended(user);
        selectedUser = user;
        userForm.reset();
        modalError.hidden = true;

        document.getElementById("modalTitle").textContent = suspended ? "회원 차단 해제" : "회원 차단";
        document.getElementById("modalTarget").textContent = "대상 회원: " + user.nickname + " (" + user.email + ")";
        document.getElementById("modalGuide").textContent = suspended
            ? "차단을 해제하면 다시 로그인할 수 있습니다."
            : "차단하면 해당 회원은 로그인할 수 없습니다.";
        document.getElementById("reasonField").hidden = suspended;
        const currentReason = document.getElementById("currentReason");
        currentReason.hidden = !suspended;
        currentReason.querySelector("span").textContent = user.suspendReason || "정보 없음";
        submitBtn.textContent = suspended ? "해제" : "차단";
        submitBtn.className = "btn " + (suspended ? "btn--primary" : "btn--danger");
        modal.showModal();
    }

    function showModalError(message) {
        modalError.textContent = message;
        modalError.hidden = false;
    }

    document.getElementById("cancelBtn").addEventListener("click", () => modal.close());
    suspendReason.addEventListener("input", () => {
        modalError.hidden = true;
    });

    userForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const user = selectedUser;
        const suspended = isSuspended(user);
        const reason = suspendReason.value.trim();
        if (!suspended && !reason) {
            showModalError("정지 사유를 입력해 주세요.");
            suspendReason.focus();
            return;
        }

        submitBtn.disabled = true;  // 중복 전송 방지
        try {
            const url = USERS_API + "/" + user.userId;
            if (suspended) {
                await Api.post(url + "/unsuspend");
            } else {
                await Api.post(url + "/suspend", {suspendReason: reason});
            }
            // 처리 중에 창을 닫고 다른 회원을 연 경우에는 그 창을 유지
            if (selectedUser === user) {
                modal.close();
            }
            loadUsers(currentPage);
        } catch (err) {
            console.error(err);
            if (selectedUser === user) {
                showModalError(err.message);
            }
        } finally {
            submitBtn.disabled = false;
        }
    });

    /* ---------- 시작 ---------- */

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

    loadUsers(0);
    loadPendingCount();
})();
