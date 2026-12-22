async function loadPopularPosts(regionId) {
    const list = document.getElementById('popularPostList');

    let url = '/api/posts?sort=likes&page=0';
    if (regionId) {
        url += `&regionId=${regionId}`;
    }

    const response = await fetch(url);
    if (!response.ok) {
        return;
    }

    const data = await response.json();
    list.innerHTML = '';

    data.postList.slice(0, 8).forEach(post => {
        const card = document.createElement('article');
        card.className = 'popular-post-card';

        const photo = document.createElement('div');
        photo.className = 'popular-post-photo';

        if (post.thumbnailUrl) {
            const img = document.createElement('img');
            img.src = post.thumbnailUrl;
            img.alt = post.title;
            photo.appendChild(img);
        }

        const body = document.createElement('div');
        body.className = 'popular-post-body';

        const title = document.createElement('h3');
        title.textContent = post.title;

        const meta = document.createElement('p');
        meta.textContent = `${post.writerNickname} · 좋아요 ${post.likeCount}`;

        body.append(title, meta);
        card.append(photo, body);
        card.addEventListener('click', () => renderSelectedPost(post));
        list.appendChild(card);
    });

    if (data.postList.length > 0) {
        renderSelectedPost(data.postList[0]);
    } else {
        document.getElementById('selectedPost').innerHTML = '';
    }
}

function renderSelectedPost(post) {
    const box = document.getElementById('selectedPost');
    box.innerHTML = '';

    if (post.thumbnailUrl) {
        const img = document.createElement('img');
        img.src = post.thumbnailUrl;
        img.alt = post.title;
        box.appendChild(img);
    }

    const title = document.createElement('h3');
    title.textContent = post.title;

    const meta = document.createElement('p');
    meta.textContent = `${post.writerNickname} · 좋아요 ${post.likeCount} · 조회 ${post.viewCount}`;

    const link = document.createElement('a');
    link.href = `/posts/${post.postId}`;
    link.textContent = '상세보기';

    box.append(title, meta, link);
}

document.querySelectorAll('.region-filter button').forEach(button => {
    button.addEventListener('click', () => {
        document.querySelectorAll('.region-filter button').forEach(other => {
            other.classList.toggle('active', other === button);
        });
        loadPopularPosts(button.dataset.regionId);
    });
});

loadPopularPosts();