// 작성자 : 박지훈, 작성일 : 2026-12-22
// SCR-07 게시글 목록 : 더 보기를 누르면 다음 페이지의 카드를 아래에 이어 붙임
(() => {
    const postList = document.getElementById("postList");

    async function loadMore(event) {
        event.preventDefault();
        const moreButton = event.currentTarget;
        if (moreButton.classList.contains("disabled")) {
            return;
        }
        moreButton.classList.add("disabled");

        try {
            const response = await fetch(moreButton.href);
            if (!response.ok) {
                throw new Error("목록 조회 실패 : " + response.status);
            }
            const nextPage = new DOMParser().parseFromString(await response.text(), "text/html");
            postList.append(...nextPage.querySelectorAll("#postList .post-card"));

            // 다음 페이지가 더 있으면 주소만 바꾸고, 없으면 버튼을 없앰
            const nextButton = nextPage.getElementById("moreButton");
            if (nextButton) {
                moreButton.href = nextButton.getAttribute("href");
            } else {
                moreButton.remove();
            }
        } catch (err) {
            console.error(err);
            alert("게시글을 더 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.");
        } finally {
            moreButton.classList.remove("disabled");
        }
    }

    document.getElementById("moreButton")?.addEventListener("click", loadMore);
})();
