// 작성자 : 박도영, 작성일 : 2026-12-23
// SCR-06 다른 회원 프로필 (/users/{userId})
(() => {
    // BE API (UserProfileApiController)
    // - 프로필 : GET /api/users/{userId}   비회원도 조회 가능, 없는 회원이면 1010
    //            → { nickname, profileImageUrl, postCount, commentCount, followerCount, followingCount,
    //                mine(본인), following(내가 팔로우 중), withdrawn(탈퇴한 회원) }
    // - 게시글 : GET /api/users/{userId}/posts?page=   비회원도 조회 가능, 팔로우 공개 글은 팔로워에게만
    //            → { postList: [{ postId, title, thumbnailUrl, shootingLocationAddress, shootingDate,
    //                             likeCount, commentCount }], page, hasNext }
    // - 댓글   : GET /api/users/{userId}/comments?page=   비회원이면 401, 볼 수 없는 글의 댓글은 제외
    //            → { commentList: [{ commentId, postId, postTitle, content, createdAt }], page, hasNext }
    // - 팔로워 : GET /api/users/{userId}/followers?page=   비회원이면 401
    // - 팔로잉 : GET /api/users/{userId}/followings?page=  비회원이면 401
    //            → { userList: [{ userId, nickname, profileImageUrl, postCount, mine, following, withdrawn }], page, hasNext }
    // 다른 파트 API : POST /api/follows/create/{userId}, DELETE /api/follows/delete/{userId},
    //                 POST /api/chat-rooms { targetUserId } → { chatRoomId }
    const userId = Number(location.pathname.split("/")[2]);
    const USER_API = `/api/users/${userId}`;
    const NOT_FOUND_USER = 1010;

    const isLogin = document.getElementById("profilePage").dataset.login === "true";
    const followButton = document.getElementById("followButton");
    const chatButton = document.getElementById("chatButton");
    const followDialog = document.getElementById("followDialog");
    const followPanel = document.getElementById("followPanel");

    const LISTS = {
        posts: {listKey: "postList", empty: "작성한 게시글이 없습니다.", createItem: createPostCard},
        comments: {listKey: "commentList", empty: "작성한 댓글이 없습니다.", createItem: createComment, loginOnly: true},
        followers: {listKey: "userList", empty: "팔로워가 없습니다.", createItem: createFollowItem},
        followings: {listKey: "userList", empty: "팔로우한 회원이 없습니다.", createItem: createFollowItem}
    };

    let profile = null;
    let currentFollowTab = null;

    function goLogin() {
        location.href = "/login?redirect=" + encodeURIComponent(location.pathname + location.hash);
    }

    function handleError(err) {
        console.error(err);
        if (err.status === 401) {
            goLogin();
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

    // 사진을 불러오지 못하면 지워서 회색 배경만 보이게 함
    function createImage(url, alt) {
        const image = document.createElement("img");
        image.src = url;
        image.alt = alt;
        image.addEventListener("error", () => image.remove());
        return image;
    }

    // "2026-12-10T09:00:00" → "2026.12.10"
    function formatDate(dateTime) {
        return dateTime ? dateTime.slice(0, 10).replaceAll("-", ".") : "";
    }

    /* ---------- ① 프로필 ---------- */

    async function loadProfile() {
        const profileError = document.getElementById("profileError");
        try {
            profile = await Api.get(USER_API);
        } catch (err) {
            handleError(err);
            if (err.code === NOT_FOUND_USER) {
                alert("존재하지 않는 회원입니다.");
                location.replace("/");
                return;
            }
            profileError.textContent = "회원 정보를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
            profileError.hidden = false;
            return;
        }

        const nickname = getNickname(profile);
        document.title = `${nickname} - Stars over me`;
        document.getElementById("profileNickname").textContent = nickname;
        document.getElementById("profileAvatar").replaceChildren(
            ...(profile.profileImageUrl ? [createImage(profile.profileImageUrl, "프로필 사진")] : [])
        );
        document.querySelectorAll("[data-count]").forEach(element => {
            element.textContent = (profile[element.dataset.count] ?? 0).toLocaleString();
        });
        showFollowing(followButton, profile.following);
        document.getElementById("profileActions").hidden = !isLogin || profile.mine || profile.withdrawn;
        const mapLink = document.getElementById("profileMap");
        mapLink.href = profile.mine ? "/map" : "/map/" + userId;
        mapLink.hidden = profile.withdrawn;
        profileError.hidden = true;
    }

    function getNickname(user) {
        return user.withdrawn ? "탈퇴한 회원" : user.nickname;
    }

    /* ---------- ③ 팔로우 · ⑥ 채팅 ---------- */

    function showFollowing(button, following) {
        button.textContent = following ? "팔로잉 ✓" : "팔로우";
        button.classList.toggle("primary", !following);
    }

    async function toggleFollow(button, targetId, user) {
        if (!isLogin) {
            goLogin();
            return;
        }
        await withDisabled(button, async () => {
            try {
                if (user.following) {
                    await Api.delete(`/api/follows/delete/${targetId}`);
                } else {
                    await Api.post(`/api/follows/create/${targetId}`);
                }
                user.following = !user.following;
                showFollowing(button, user.following);
                await loadProfile();    // 팔로워 · 팔로잉 수 갱신
            } catch (err) {
                handleError(err);
                alert(err.message);
            }
        });
    }

    followButton.addEventListener("click", () => toggleFollow(followButton, userId, profile));

    // 이미 있는 채팅방이면 서버가 기존 채팅방을 돌려줌
    chatButton.addEventListener("click", () => {
        if (!isLogin) {
            goLogin();
            return;
        }
        withDisabled(chatButton, async () => {
            try {
                const chatRoom = await Api.post("/api/chat-rooms", {targetUserId: userId});
                location.href = "/chat-rooms?roomId=" + chatRoom.chatRoomId;
            } catch (err) {
                handleError(err);
                alert(err.message);
            }
        });
    });

    /* ---------- 목록 공통 ---------- */

    // page 가 0 이면 새로 그리고, 그 뒤로는 아래에 이어 붙임
    // isCurrent : 응답을 기다리는 동안 다른 탭으로 바뀌었으면 그리지 않음
    async function loadList(name, page, panel, isCurrent = () => true) {
        const {listKey, empty, createItem} = LISTS[name];
        const list = panel.querySelector("[data-list]");
        const message = panel.querySelector("[data-message]");
        const moreButton = panel.querySelector("[data-more]");

        await withDisabled(moreButton, async () => {
            try {
                const data = await Api.get(`${USER_API}/${name}?page=${page}`);
                if (!isCurrent()) {
                    return;
                }
                if (page === 0) {
                    list.replaceChildren();
                }
                list.append(...data[listKey].map(createItem));
                message.textContent = empty;
                message.hidden = list.children.length > 0;
                moreButton.hidden = !data.hasNext;
                moreButton.onclick = () => loadList(name, page + 1, panel, isCurrent);
            } catch (err) {
                handleError(err);
                if (!isCurrent()) {
                    return;
                }
                LISTS[name].loaded = page > 0;      // 첫 조회가 실패하면 탭을 다시 열 때 재시도
                message.textContent = "목록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.";
                message.hidden = false;
            }
        });
    }

    /* ---------- ④ 게시글 · 댓글 탭 ---------- */

    function showTab() {
        const current = location.hash === "#comments" ? "comments" : "posts";
        if (LISTS[current].loginOnly && !isLogin) {
            // 뒤로가기 한 번에 프로필로 돌아가도록 #comments 기록을 로그인 화면으로 바꿈
            location.replace("/login?redirect=" + encodeURIComponent(location.pathname + location.hash));
            return;
        }

        document.querySelectorAll("[data-panel]").forEach(panel => {
            panel.hidden = panel.dataset.panel !== current;
        });
        document.querySelectorAll("nav.mypage-tabs a").forEach(link => {
            if (link.hash === "#" + current) {
                link.setAttribute("aria-current", "page");
            } else {
                link.removeAttribute("aria-current");
            }
        });
        if (!LISTS[current].loaded) {
            LISTS[current].loaded = true;
            loadList(current, 0, document.querySelector(`[data-panel="${current}"]`));
        }
    }

    function createPostCard(post) {
        const card = createElement("a", "post-card");
        card.href = `/posts/${post.postId}`;

        const photo = createElement("div", "post-card-photo");
        if (post.thumbnailUrl) {
            const image = createImage(post.thumbnailUrl, post.title);
            image.loading = "lazy";
            photo.append(image);
        }
        const body = createElement("div", "post-card-body");
        const place = [post.shootingLocationAddress, formatDate(post.shootingDate)].filter(Boolean).join(" · ");
        body.append(
            createElement("h2", "", post.title),
            createElement("p", "", place),
            createElement("p", "", `♥ ${post.likeCount} · 댓글 ${post.commentCount}`)
        );
        card.append(photo, body);
        return card;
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

    /* ---------- ⑤ 팔로워 · 팔로잉 목록 ---------- */

    function showFollowTab(name) {
        currentFollowTab = name;
        document.querySelectorAll("[data-follow-tab]").forEach(button => {
            button.setAttribute("aria-pressed", String(button.dataset.followTab === name));
        });
        followPanel.querySelector("[data-list]").replaceChildren();
        followPanel.querySelector("[data-message]").hidden = true;
        followPanel.querySelector("[data-more]").hidden = true;
        loadList(name, 0, followPanel, () => currentFollowTab === name);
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
            createElement("strong", "", getNickname(user)),
            createElement("span", "", `게시글 ${user.postCount}`)
        );
        link.append(avatar, info);
        item.append(link);

        if (!user.mine && !user.withdrawn) {
            const button = createElement("button", "post-button small");
            button.type = "button";
            showFollowing(button, user.following);
            button.addEventListener("click", () => toggleFollow(button, user.userId, user));
            item.append(button);
        }
        return item;
    }

    document.querySelectorAll("[data-follow-open]").forEach(button => {
        button.addEventListener("click", () => {
            if (!isLogin) {
                goLogin();
                return;
            }
            followDialog.showModal();
            showFollowTab(button.dataset.followOpen);
        });
    });
    document.querySelectorAll("[data-follow-tab]").forEach(button => {
        button.addEventListener("click", () => showFollowTab(button.dataset.followTab));
    });
    document.getElementById("followCloseButton").addEventListener("click", () => followDialog.close());

    window.addEventListener("hashchange", showTab);
    loadProfile();
    showTab();
})();
