(() => {
    const postId = document.getElementById("postDetail").dataset.postId;
    const isLogin = document.getElementById("commentSection").dataset.login === "true";
    const commentForm = document.getElementById("commentForm");
    const commentList = document.getElementById("commentList");
    const commentCount = document.getElementById("commentCount");
    const commentInput = document.getElementById("commentInput");
    const commentLength = document.getElementById("commentLength");
    const commentCreateButton = document.getElementById("commentCreateButton");

    function goLogin() {
        location.href = "/login?redirect=" + encodeURIComponent(location.pathname);
    }

    function moveToLoginIfNeeded(err) {
        if (err.status !== 401) {
            return false;
        }
        goLogin();
        return true;
    }

    async function loadComments() {
        const comments = await Api.get(`/api/posts/${postId}/comments`);
        commentCount.textContent = comments.length;
        commentList.innerHTML = "";

        if (comments.length === 0) {
            commentList.innerHTML = `<p class="comment-empty">아직 댓글이 없습니다.</p>`;
            return;
        }

        comments.forEach(comment => {
            const item = document.createElement("div");
            item.className = "comment-item";
            item.innerHTML = `
                <div class="comment-avatar"></div>
                <div class="comment-body">
                    <div class="comment-meta">
                        <strong></strong>
                        <time>${comment.createdAt.substring(0, 10)}</time>
                    </div>
                    <p></p>
                    <div class="comment-actions"></div>
                </div>
            `;
            item.querySelector("strong").textContent = comment.nickname;
            item.querySelector("p").textContent = comment.content;

            const actions = item.querySelector(".comment-actions");

            if (comment.mine) {
                const editButton = document.createElement("button");
                editButton.type = "button";
                editButton.textContent = "수정";
                editButton.addEventListener("click", () => editComment(comment));
                actions.appendChild(editButton);
            }

            if (comment.deletable) {
                const deleteButton = document.createElement("button");
                deleteButton.type = "button";
                deleteButton.textContent = "삭제";
                deleteButton.addEventListener("click", () => deleteComment(comment));
                actions.appendChild(deleteButton);
            }

            commentList.appendChild(item);
        });
    }

    async function editComment(comment) {
        const content = prompt("댓글을 수정하세요.", comment.content);
        if (content === null || !content.trim()) {
            return;
        }

        try {
            await Api.patch(
                `/api/posts/${postId}/comments/${comment.commentId}`,
                {content: content.trim()}
            );
            await loadComments();
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                alert(err.message);
            }
        }
    }

    async function deleteComment(comment) {
        if (!confirm("댓글을 삭제할까요?")) {
            return;
        }

        try {
            await Api.delete(`/api/posts/${postId}/comments/${comment.commentId}`);
            await loadComments();
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                alert(err.message);
            }
        }
    }

    commentInput.addEventListener("input", () => {
        commentLength.textContent = `${commentInput.value.length} / 1000`;
    });

    // 비회원이 댓글 입력칸이나 등록 버튼을 누르면 로그인 화면으로 이동
    if (!isLogin) {
        commentForm.addEventListener("click", goLogin);
    }

    commentCreateButton.addEventListener("click", async () => {
        if (!isLogin) {
            return;
        }

        const content = commentInput.value.trim();
        if (!content) {
            alert("댓글을 입력하세요.");
            return;
        }

        commentCreateButton.disabled = true;
        try {
            await Api.post(`/api/posts/${postId}/comments`, {content});
            commentInput.value = "";
            commentLength.textContent = "0 / 1000";
            await loadComments();
        } catch (err) {
            if (!moveToLoginIfNeeded(err)) {
                alert(err.message);
            }
        } finally {
            commentCreateButton.disabled = false;
        }
    });

    loadComments().catch(err => alert(err.message));
})();