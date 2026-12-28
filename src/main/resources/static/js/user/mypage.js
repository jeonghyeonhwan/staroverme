// 작성자 : 박도영, 작성일 : 2026-12-23
// SCR-05 마이페이지
(() => {
    // BE API (UserApiController) : 모두 로그인한 본인 기준, 비로그인이면 401
    // - 내 정보     : GET   /api/users/me
    //                → { userId, email, nickname, role, profileImageUrl, activityAlarm, subscriptionAlarm, spotAlarm,
    //                    postCount, commentCount, likeCount, followerCount, followingCount }
    // - 내 게시글   : GET   /api/users/me/posts?page=     → { postList: [{ postId, title, thumbnailUrl, likeCount, commentCount }], page, hasNext }
    // - 닉네임 변경 : PATCH /api/users/me           { nickname }                       실패 1002 닉네임 중복
    // - 비밀번호    : PATCH /api/users/me/password  { currentPassword, newPassword }   실패 1011 현재 비밀번호 불일치, 1020 이메일 미인증
    //   인증 메일 : POST  /api/users/me/password/email-code                          회원의 이메일로 코드 발송
    //   코드 확인 : POST  /api/users/me/password/email-code/confirm  { code }        확인 후 30분 안에 변경
    // - 알림 설정   : PATCH /api/users/me/alarms    { activityAlarm, subscriptionAlarm, spotAlarm }
    // - 회원 탈퇴   : POST  /api/users/me/withdraw  { password }                       실패 1011 비밀번호 불일치, 1015 구독 중
    // - 좋아요한 글 : GET   /api/users/me/likes?page=     → 내 게시글과 같은 형식
    // - 내 댓글     : GET   /api/users/me/comments?page=  → { commentList: [{ commentId, postId, postTitle, content, createdAt }], page, hasNext }
    // - 팔로워      : GET   /api/users/{userId}/followers?page=
    // - 팔로잉      : GET   /api/users/{userId}/followings?page=
    //                → { userList: [{ userId, nickname, profileImageUrl, postCount,
    //                                 mine, following, withdrawn }], page, hasNext }
    // - 사진 변경   : PUT   /api/users/me/photo     multipart "photo"                  → { profileImageUrl }
    // TODO 결제 파트에서 가져올 API (유료회원일 때만 호출)
    // - 내 구독     : GET   /api/subscriptions/me   → { nextPaymentDate }
    // 이미 있는 API : DELETE /api/posts/{postId}, DELETE /api/posts/{postId}/likes
    //                 POST /api/follows/create/{userId}, DELETE /api/follows/delete/{userId}
    const ME_API = "/api/users/me";
    const SUBSCRIPTION_API = "/api/subscriptions/me";

    const ROLE_LABELS = {FREE: "무료회원", PREMIUM: "유료회원", ADMIN: "관리자"};
    const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;     // BE 회원가입 규칙과 동일
    const PHOTO_EXTENSIONS = ["jpg", "jpeg", "png", "webp"];        // BE UserPhotoStorage 와 동일
    const PHOTO_MAX_SIZE = 10 * 1024 * 1024;

    // 목록이 있는 탭 : 처음 열 때 조회
    const TABS = {
        posts: {
            listKey: "postList",
            empty: "작성한 게시글이 없습니다.",
            createItem: post => createPostCard(post, [
                createMenuLink("수정", `/posts/${post.postId}/edit`),
                createMenuButton("삭제", () => removePost("posts", `/api/posts/${post.postId}`, "게시글을 삭제할까요?"))
            ])
        },
        comments: {
            listKey: "commentList",
            empty: "작성한 댓글이 없습니다.",
            createItem: createComment
        },
        likes: {
            listKey: "postList",
            empty: "좋아요한 게시글이 없습니다.",
            createItem: post => createPostCard(post, [
                createMenuButton("좋아요 취소", () => removePost("likes", `/api/posts/${post.postId}/likes`, "좋아요를 취소할까요?"))
            ])
        }
    };

    const FOLLOW_EMPTY = {followers: "팔로워가 없습니다.", followings: "팔로우한 회원이 없습니다."};

    const followDialog = document.getElementById("followDialog");
    const followPanel = document.getElementById("followPanel");
    let myUserId = null;            // 내 정보를 조회한 뒤에 채워짐
    let currentFollowTab = null;

    const nicknameInput = document.getElementById("nickname");
    const alarmForm = document.getElementById("alarmForm");
    const alarmError = document.getElementById("alarmError");
    const passwordDialog = document.getElementById("passwordDialog");
    const passwordForm = document.getElementById("passwordForm");
    const codeInput = document.getElementById("passwordCode");
    const codeRow = document.getElementById("passwordCodeRow");
    const codeTimer = document.getElementById("passwordCodeTimer");
    const codeSendButton = document.getElementById("passwordCodeSendButton");
    const codeConfirmButton = document.getElementById("passwordCodeConfirmButton");
    const CODE_VALID_SECONDS = 5 * 60;      // BE EmailVerificationService 의 CODE_VALID_MINUTES 와 동일
    let codeState = "none";                 // none : 발송 전, sent : 코드 입력 대기, verified : 인증 완료
    let codeTimerId = null;
    const withdrawDialog = document.getElementById("withdrawDialog");
    const withdrawForm = document.getElementById("withdrawForm");

    // 로그인이 풀렸으면 로그인 화면으로 이동
    function handleError(err) {
        console.error(err);
        if (err.status === 401) {
            location.replace("/login?redirect=" + encodeURIComponent("/mypage" + location.hash));
        }
    }

    // 처리하는 동안 버튼을 막아 중복 전송 방지
    async function withDisabled(button, action) {
        button.disabled = true;
        try {
            await action();
        } finally {
            button.disabled = false;
        }
    }

    function createElement(tag, className, text) {
        const element = document.createElement(tag);
        if (className) {
            element.className = className;
        }
        if (text !== undefined) {
            element.textContent = text;
        }
        return element;
    }

    /* ---------- ① 프로필 ---------- */

    async function loadProfile() {
        const profileError = document.getElementById("profileError");
        try {
            const user = await Api.get(ME_API);
            myUserId = user.userId;
            const roleLabel = ROLE_LABELS[user.role] ?? "-";
            const profileRole = document.getElementById("profileRole");
            profileRole.textContent = roleLabel;
            profileRole.hidden = false;
            document.getElementById("subscriptionRole").textContent = roleLabel;
            showNickname(user.nickname);
            document.getElementById("profileEmail").textContent = user.email;
            showAvatar(user.profileImageUrl);
            document.querySelectorAll("[data-count]").forEach(element => {
                element.textContent = (user[element.dataset.count] ?? 0).toLocaleString();
            });
            alarmForm.querySelectorAll("input").forEach(input => {
                input.checked = user[input.name];
                input.disabled = false;
            });
            profileError.hidden = true;
            return user;
        } catch (err) {
            handleError(err);
            profileError.textContent = "회원 정보를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
            profileError.hidden = false;
            return null;
        }
    }

    function showNickname(nickname) {
        document.getElementById("profileNickname").textContent = nickname;
        nicknameInput.value = nickname;
    }

    // 프로필 영역과 설정 탭의 사진을 함께 변경 (사진이 없으면 회색 원)
    function showAvatar(url) {
        document.querySelectorAll("[data-avatar]").forEach(avatar => {
            avatar.replaceChildren();
            if (url) {
                avatar.append(createImage(url, "프로필 사진"));
            }
        });
    }

    function createImage(url, alt) {
        const image = document.createElement("img");
        image.src = url;
        image.alt = alt;
        image.addEventListener("error", () => image.remove());
        return image;
    }

    // ⑤ 다음 결제일 : 결제 파트 값을 가져와 표시만 함
    async function loadSubscription() {
        document.getElementById("nextPaymentRow").hidden = false;
        try {
            const subscription = await Api.get(SUBSCRIPTION_API);
            document.getElementById("nextPaymentDate").textContent = formatDate(subscription?.nextPaymentDate);
        } catch (err) {
            console.error(err);     // 구독 조회가 실패해도 나머지 설정은 그대로 이용
        }
    }

    // "2026-12-10T09:00:00" → "2026.12.10"
    function formatDate(dateTime) {
        return dateTime ? dateTime.slice(0, 10).replaceAll("-", ".") : "-";
    }

    /* ---------- ② 탭 ---------- */

    function showTab() {
        const hash = location.hash.slice(1);
        const current = hash === "settings" || Object.hasOwn(TABS, hash) ? hash : "posts";

        document.querySelectorAll("[data-panel]").forEach(panel => {
            panel.hidden = panel.dataset.panel !== current;
        });
        document.querySelectorAll(".mypage-tabs a").forEach(link => {
            if (link.hash === "#" + current) {
                link.setAttribute("aria-current", "page");
            } else {
                link.removeAttribute("aria-current");
            }
        });
        if (TABS[current] && !TABS[current].loaded) {
            loadList(current, 0);
        }
    }

    /* ---------- ③ 목록 ---------- */

    // page 가 0 이면 새로 그리고, 그 뒤로는 아래에 이어 붙임
    async function loadList(name, page) {
        const tab = TABS[name];
        const panel = document.querySelector(`[data-panel="${name}"]`);
        const list = panel.querySelector("[data-list]");
        const message = panel.querySelector("[data-message]");
        const moreButton = panel.querySelector("[data-more]");
        tab.loaded = true;

        await withDisabled(moreButton, async () => {
            try {
                const data = await Api.get(`${ME_API}/${name}?page=${page}`);
                if (page === 0) {
                    list.replaceChildren();
                }
                list.append(...data[tab.listKey].map(tab.createItem));
                message.textContent = tab.empty;
                message.hidden = list.children.length > 0;
                moreButton.hidden = !data.hasNext;
                moreButton.onclick = () => loadList(name, page + 1);
            } catch (err) {
                handleError(err);
                tab.loaded = page > 0;      // 첫 조회가 실패하면 탭을 다시 열 때 재시도
                message.textContent = "목록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
                message.hidden = false;
            }
        });
    }

    function createPostCard(post, menuItems) {
        const card = createElement("article", "post-card");
        const link = createElement("a");
        link.href = `/posts/${post.postId}`;

        const photo = createElement("div", "post-card-photo");
        if (post.thumbnailUrl) {
            const image = createImage(post.thumbnailUrl, post.title);
            image.loading = "lazy";
            photo.append(image);
        }
        const body = createElement("div", "post-card-body");
        body.append(
            createElement("h2", "", post.title),
            createElement("p", "", `♥ ${post.likeCount} · 댓글 ${post.commentCount}`)
        );
        link.append(photo, body);

        const menu = createElement("details", "mypage-menu");
        const summary = createElement("summary", "", "…");
        summary.setAttribute("aria-label", post.title + " 메뉴");
        const menuList = createElement("div", "mypage-menu-list");
        menuList.append(...menuItems);
        menu.append(summary, menuList);

        card.append(link, menu);
        return card;
    }

    function createMenuLink(text, href) {
        const link = createElement("a", "", text);
        link.href = href;
        return link;
    }

    function createMenuButton(text, onClick) {
        const button = createElement("button", "", text);
        button.type = "button";
        button.addEventListener("click", () => withDisabled(button, onClick));
        return button;
    }

    // 게시글 삭제 · 좋아요 취소 : 처리 후 목록과 개수를 다시 조회
    async function removePost(name, url, question) {
        if (!confirm(question)) {
            return;
        }
        try {
            await Api.delete(url);
        } catch (err) {
            handleError(err);
            alert(err.message);
            return;
        }
        // 삭제한 글이 다른 탭에도 있을 수 있으므로 다음에 열 때 다시 조회
        Object.values(TABS).forEach(tab => tab.loaded = false);
        await Promise.all([loadList(name, 0), loadProfile()]);
    }

    function createComment(comment) {
        const link = createElement("a", "mypage-comment");
        link.href = `/posts/${comment.postId}`;
        const info = createElement("div", "mypage-comment-info");
        info.append(
            createElement("span", "", comment.postTitle),
            createElement("time", "", formatDate(comment.createdAt))
        );
        link.append(createElement("p", "", comment.content), info);
        return link;
    }

    /* ---------- 팔로워 · 팔로잉 목록 ---------- */

    function showFollowTab(name) {
        currentFollowTab = name;
        document.querySelectorAll("[data-follow-tab]").forEach(button => {
            button.setAttribute("aria-pressed", String(button.dataset.followTab === name));
        });
        followPanel.querySelector("[data-list]").replaceChildren();
        followPanel.querySelector("[data-message]").hidden = true;
        followPanel.querySelector("[data-more]").hidden = true;
        loadFollowList(name, 0);
    }

    async function loadFollowList(name, page) {
        const list = followPanel.querySelector("[data-list]");
        const message = followPanel.querySelector("[data-message]");
        const moreButton = followPanel.querySelector("[data-more]");

        await withDisabled(moreButton, async () => {
            try {
                const data = await Api.get(`/api/users/${myUserId}/${name}?page=${page}`);
                if (currentFollowTab !== name) {
                    return;     // 응답을 기다리는 동안 다른 탭으로 바뀐 경우
                }
                if (page === 0) {
                    list.replaceChildren();
                }
                list.append(...data.userList.map(createFollowItem));
                message.textContent = FOLLOW_EMPTY[name];
                message.hidden = list.children.length > 0;
                moreButton.hidden = !data.hasNext;
                moreButton.onclick = () => loadFollowList(name, page + 1);
            } catch (err) {
                handleError(err);
                if (currentFollowTab === name) {
                    message.textContent = "목록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
                    message.hidden = false;
                }
            }
        });
    }

    function createFollowItem(user) {
        const item = createElement("div", "profile-follow-item");
        const link = createElement("a");
        link.href = `/users/${user.userId}`;
        const avatar = createElement("div", "mypage-avatar");
        if (user.profileImageUrl) {
            avatar.append(createImage(user.profileImageUrl, ""));
        }
        const info = createElement("div");
        info.append(
            createElement("strong", "", user.nickname),
            createElement("span", "", `게시글 ${user.postCount}`)
        );
        link.append(avatar, info);
        item.append(link);

        if (!user.withdrawn) {
            const button = createElement("button", "post-button small");
            button.type = "button";
            showFollowing(button, user.following);
            button.addEventListener("click", () => withDisabled(button, () => toggleFollow(button, user)));
            item.append(button);
        }
        return item;
    }

    function showFollowing(button, following) {
        button.textContent = following ? "팔로잉 ✓" : "팔로우";
        button.classList.toggle("primary", !following);
    }

    async function toggleFollow(button, user) {
        try {
            if (user.following) {
                await Api.delete(`/api/follows/delete/${user.userId}`);
            } else {
                await Api.post(`/api/follows/create/${user.userId}`);
            }
            user.following = !user.following;
            showFollowing(button, user.following);
            await loadProfile();    // 팔로잉 수 갱신
        } catch (err) {
            handleError(err);
            alert(err.message);
        }
    }

    document.querySelectorAll("[data-follow-open]").forEach(button => {
        button.addEventListener("click", () => {
            if (myUserId === null) {
                return;     // 내 정보를 아직 불러오지 못한 경우
            }
            followDialog.showModal();
            showFollowTab(button.dataset.followOpen);
        });
    });
    document.querySelectorAll("[data-follow-tab]").forEach(button => {
        button.addEventListener("click", () => showFollowTab(button.dataset.followTab));
    });

    // 카드 메뉴 바깥을 누르면 닫기
    document.addEventListener("click", event => {
        document.querySelectorAll(".mypage-menu[open]").forEach(menu => {
            if (!menu.contains(event.target)) {
                menu.open = false;
            }
        });
    });

    /* ---------- 설정 : 프로필 사진 · 닉네임 ---------- */

    document.getElementById("photo").addEventListener("change", async event => {
        const input = event.target;
        const file = input.files[0];
        if (!file) {
            return;
        }
        const extension = file.name.split(".").pop().toLowerCase();
        if (!PHOTO_EXTENSIONS.includes(extension)) {
            FieldMsg.show("photo", "jpg, jpeg, png, webp 사진만 올릴 수 있습니다.");
        } else if (file.size > PHOTO_MAX_SIZE) {
            FieldMsg.show("photo", "10MB 이하의 사진만 올릴 수 있습니다.");
        } else {
            FieldMsg.show("photo", "사진을 올리는 중입니다.", "");
            await withDisabled(input, () => uploadPhoto(file));
        }
        input.value = "";   // 같은 파일을 다시 골라도 change 가 발생하도록 비움
    });

    // 공통 Api 는 JSON 전용이라 파일은 직접 전송
    async function uploadPhoto(file) {
        const formData = new FormData();
        formData.append("photo", file);
        try {
            const response = await fetch(ME_API + "/photo", {method: "PUT", body: formData});
            const data = await response.json().catch(() => null);
            if (!response.ok) {
                throw new ApiError(response.status, data?.code ?? null, data?.message);
            }
            showAvatar(data.profileImageUrl);
            FieldMsg.show("photo", "프로필 사진을 변경했습니다.", "success");
        } catch (err) {
            handleError(err);
            const message = err instanceof ApiError && err.message;
            FieldMsg.show("photo", message || "사진을 변경하지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    document.getElementById("nicknameForm").addEventListener("submit", async event => {
        event.preventDefault();
        const nickname = nicknameInput.value.trim();
        if (nickname.length < 2 || nickname.length > 12) {
            FieldMsg.show("nickname", "닉네임은 2~12자로 입력해 주세요.");
            return;
        }
        await withDisabled(event.submitter, async () => {
            try {
                await Api.patch(ME_API, {nickname});
                showNickname(nickname);
                FieldMsg.show("nickname", "닉네임을 변경했습니다.", "success");
            } catch (err) {
                handleError(err);
                FieldMsg.show("nickname", err.message);
            }
        });
    });

    /* ---------- 설정 : 알림 수신 ---------- */

    alarmForm.addEventListener("change", async event => {
        const inputs = [...alarmForm.querySelectorAll("input")];
        const body = Object.fromEntries(inputs.map(input => [input.name, input.checked]));
        alarmError.hidden = true;
        inputs.forEach(input => input.disabled = true);
        try {
            await Api.patch(ME_API + "/alarms", body);
        } catch (err) {
            handleError(err);
            event.target.checked = !event.target.checked;   // 저장하지 못했으면 원래대로
            alarmError.textContent = "알림 설정을 저장하지 못했습니다. 잠시 후 다시 시도해 주세요.";
            alarmError.hidden = false;
        } finally {
            inputs.forEach(input => input.disabled = false);
        }
    });

    /* ---------- 설정 : 비밀번호 변경 · 회원 탈퇴 ---------- */

    function openDialog(dialog) {
        dialog.querySelector("form").reset();
        dialog.querySelectorAll("input").forEach(input => FieldMsg.clear(input.id));
        dialog.showModal();
    }

    document.getElementById("passwordOpenButton").addEventListener("click", () => {
        openDialog(passwordDialog);
        setCodeState(codeState);    // 창을 닫았다 열어도 인증 상태는 유지
    });
    document.getElementById("withdrawOpenButton").addEventListener("click", () => openDialog(withdrawDialog));
    document.querySelectorAll("[data-close]").forEach(button => {
        button.addEventListener("click", () => button.closest("dialog").close());
    });
    // 다시 입력하면 오류 문구 정리
    document.querySelectorAll("dialog input, #nickname").forEach(input => {
        input.addEventListener("input", () => FieldMsg.clear(input.id));
    });

    // 비밀번호 변경 이메일 인증 : 상태에 맞게 입력칸·버튼·안내 문구 표시
    function setCodeState(state) {
        codeState = state;
        codeRow.hidden = state !== "sent";
        codeSendButton.disabled = state === "verified";
        codeSendButton.textContent = {none: "인증 메일 받기", sent: "재전송", verified: "인증 완료"}[state];
        if (state !== "sent") {
            clearInterval(codeTimerId);
            codeTimer.textContent = "";
            codeInput.value = "";
        }
        if (state === "sent") {
            FieldMsg.show("passwordCode", "가입한 이메일로 인증 메일을 보냈습니다. 메일이 없으면 스팸함도 확인해 주세요.", "");
        } else if (state === "verified") {
            FieldMsg.show("passwordCode", "이메일 인증이 완료되었습니다.", "success");
        } else {
            FieldMsg.clear("passwordCode");
        }
    }

    function startCodeTimer() {
        const endAt = Date.now() + CODE_VALID_SECONDS * 1000;

        function tick() {
            const left = Math.max(0, Math.ceil((endAt - Date.now()) / 1000));
            codeTimer.textContent = `${Math.floor(left / 60)}:${String(left % 60).padStart(2, "0")}`;
            if (left === 0) {
                setCodeState("none");
                FieldMsg.show("passwordCode", "인증 코드가 만료되었습니다. 인증 메일을 다시 받아 주세요.");
            }
        }

        clearInterval(codeTimerId);
        codeTimerId = setInterval(tick, 1000);
        tick();
    }

    codeSendButton.addEventListener("click", async () => {
        codeSendButton.disabled = true;
        codeConfirmButton.disabled = true;      // 보내는 동안 이전 코드를 확인하지 않게 막음
        codeSendButton.textContent = "보내는 중...";
        try {
            await Api.post(ME_API + "/password/email-code");
            codeInput.value = "";
            setCodeState("sent");
            startCodeTimer();
            codeInput.focus();
        } catch (err) {
            handleError(err);
            setCodeState(codeState);
            FieldMsg.show("passwordCode", err.message);     // 1024 : 재전송 간격 제한
        } finally {
            codeConfirmButton.disabled = false;
        }
    });

    async function confirmCode() {
        const code = codeInput.value.trim();
        if (!/^\d{6}$/.test(code)) {
            FieldMsg.show("passwordCode", "인증 코드는 숫자 6자리입니다.");
            return;
        }
        codeSendButton.disabled = true;
        await withDisabled(codeConfirmButton, async () => {
            try {
                await Api.post(ME_API + "/password/email-code/confirm", {code});
                setCodeState("verified");
            } catch (err) {
                handleError(err);
                codeSendButton.disabled = false;
                FieldMsg.show("passwordCode", err.message);
            }
        });
    }

    codeConfirmButton.addEventListener("click", confirmCode);
    codeInput.addEventListener("keydown", event => {
        if (event.key === "Enter") {
            event.preventDefault();     // 비밀번호 변경 대신 코드 확인
            if (!codeConfirmButton.disabled) {
                confirmCode();
            }
        }
    });

    passwordForm.addEventListener("submit", async event => {
        event.preventDefault();
        const currentPassword = document.getElementById("currentPassword").value;
        const newPassword = document.getElementById("newPassword").value;
        const newPasswordConfirm = document.getElementById("newPasswordConfirm").value;

        const errors = {
            currentPassword: currentPassword ? "" : "현재 비밀번호를 입력해 주세요.",
            newPassword: PASSWORD_REGEX.test(newPassword) ? "" : "비밀번호는 영문과 숫자를 포함해 8자 이상이어야 합니다.",
            newPasswordConfirm: newPassword === newPasswordConfirm ? "" : "비밀번호가 일치하지 않습니다."
        };
        Object.entries(errors).forEach(([id, message]) => FieldMsg.show(id, message, message ? "error" : ""));
        if (codeState !== "verified") {
            FieldMsg.show("passwordCode", "이메일 인증을 완료해 주세요.");
        }
        if (codeState !== "verified" || Object.values(errors).some(Boolean)) {
            return;
        }

        await withDisabled(event.submitter, async () => {
            try {
                await Api.patch(ME_API + "/password", {currentPassword, newPassword});
                setCodeState("none");       // 사용한 인증은 서버에서 삭제됨
                passwordDialog.close();
                alert("비밀번호를 변경했습니다.");
            } catch (err) {
                handleError(err);
                // 1020 : 인증 후 30분이 지나 만료
                if (err.code === 1020) {
                    setCodeState("none");
                    FieldMsg.show("passwordCode", "이메일 인증이 만료되었습니다. 다시 인증해 주세요.");
                    return;
                }
                // 1011 : 현재 비밀번호 불일치
                FieldMsg.show(err.code === 1011 ? "currentPassword" : "newPasswordConfirm", err.message);
            }
        });
    });

    withdrawForm.addEventListener("submit", async event => {
        event.preventDefault();
        const password = document.getElementById("withdrawPassword").value;
        if (!password) {
            FieldMsg.show("withdrawPassword", "비밀번호를 입력해 주세요.");
            return;
        }
        await withDisabled(event.submitter, async () => {
            try {
                await Api.post(ME_API + "/withdraw", {password});
                alert("탈퇴가 완료되었습니다.");
                location.replace("/");
            } catch (err) {
                handleError(err);
                FieldMsg.show("withdrawPassword", err.message);     // 비밀번호 불일치, 구독 중 등 BE 안내 문구
            }
        });
    });

    /* ---------- 시작 ---------- */

    window.addEventListener("hashchange", showTab);
    showTab();
    loadProfile().then(user => {
        if (user?.role === "PREMIUM") {
            loadSubscription();
        }
    });
})();
