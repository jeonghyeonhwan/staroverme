// 작성자 : 박지훈, 작성일 : 2026-12-22
// SCR-09 게시글 상세 : 사진 넘겨보기, 좋아요, 신고, 삭제
(() => {
    const postId = document.getElementById("postDetail").dataset.postId;
    const likeButton = document.getElementById("likeButton");
    const deleteDialog = document.getElementById("deleteDialog");
    const reportDialog = document.getElementById("reportDialog");

    // 로그인이 필요하면 로그인 화면으로 보내고, 로그인 후 이 글로 돌아옴
    function moveToLoginIfNeeded(err) {
        if (err.status !== 401) {
            return false;
        }
        location.href = "/login?redirect=" + encodeURIComponent(location.pathname);
        return true;
    }

    /* ---------- 사진 ---------- */

    const thumbList = document.querySelectorAll(".post-thumb");
    thumbList.forEach(thumb => {
        thumb.addEventListener("click", () => {
            document.getElementById("mainPhoto").src = thumb.querySelector("img").src;
            thumbList.forEach(other => other.classList.toggle("active", other === thumb));
        });
    });

    /* ---------- 좋아요 ---------- */

    likeButton.addEventListener("click", async () => {
        const url = `/api/posts/${postId}/likes`;
        const liked = likeButton.classList.contains("active");

        likeButton.disabled = true;
        try {
            const result = liked ? await Api.delete(url) : await Api.post(url);
            likeButton.classList.toggle("active", result.liked);
            likeButton.setAttribute("aria-pressed", result.liked);
            document.getElementById("likeCount").textContent = result.likeCount;
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                alert(err.message);
            }
        } finally {
            likeButton.disabled = false;
        }
    });

    /* ---------- 창 닫기 ---------- */

    document.querySelectorAll("dialog [data-close]").forEach(button => {
        button.addEventListener("click", () => button.closest("dialog").close());
    });

    /* ---------- 삭제 (작성자) ---------- */

    document.getElementById("deleteOpenButton")?.addEventListener("click", () => deleteDialog.showModal());

    document.getElementById("deleteButton")?.addEventListener("click", async (event) => {
        const button = event.currentTarget;
        button.disabled = true;
        try {
            await Api.delete(`/api/posts/${postId}`);
            location.replace("/posts");
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                document.getElementById("deleteError").textContent = err.message;
                button.disabled = false;
            }
        }
    });

    /* ---------- 신고 (작성자가 아닌 회원) ---------- */

    document.getElementById("reportOpenButton")?.addEventListener("click", () => {
        FieldMsg.clear("reportReason");
        reportDialog.showModal();
    });

    document.getElementById("reportForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        const reasonInput = document.getElementById("reportReason");
        const reportButton = document.getElementById("reportButton");
        const reason = reasonInput.value.trim();

        if (!reason) {
            FieldMsg.show("reportReason", "신고 사유를 입력해 주세요.");
            return;
        }

        reportButton.disabled = true;
        try {
            await Api.post(`/api/posts/${postId}/reports`, {reason});
            reportDialog.close();
            reasonInput.value = "";
            alert("신고가 접수되었습니다.");
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                FieldMsg.show("reportReason", err.message);
            }
        } finally {
            reportButton.disabled = false;
        }
    });
})();
