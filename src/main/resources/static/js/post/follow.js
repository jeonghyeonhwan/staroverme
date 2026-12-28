(() => {
    const detail = document.getElementById('postDetail');
    const writerId = detail.dataset.writerId;
    const followButton = document.getElementById('followButton');
    const chatStartButton = document.getElementById('chatStartButton');

    let following = detail.dataset.following === 'true';

    function renderFollowButton() {
        if (!followButton) {
            return;
        }
        followButton.textContent = following ? '팔로잉' : '팔로우';
    }

    if (followButton) {
        followButton.addEventListener('click', async () => {
            try {
                if (following) {
                    await Api.delete(`/api/follows/delete/${writerId}`);
                    following = false;
                } else {
                    await Api.post(`/api/follows/create/${writerId}`);
                    following = true;
                }
            } catch (error) {
                if (error.status === 401) {
                    location.href = '/login?redirect=' + encodeURIComponent(location.pathname);
                    return;
                }
                if (!following && error.message && error.message.includes('이미')) {
                    following = true;
                } else {
                    alert(error.message || '팔로우하지 못했습니다.');
                }
            }
            renderFollowButton();
        });
    }

    if (chatStartButton) {
        chatStartButton.addEventListener('click', async () => {
            try {
                const chatRoom = await Api.post('/api/chat-rooms', {
                    targetUserId: Number(writerId)
                });
                location.href = '/chat-rooms?roomId=' + chatRoom.chatRoomId;
            } catch (error) {
                if (error.status === 401) {
                    location.href = '/login?redirect=' + encodeURIComponent(location.pathname);
                    return;
                }
                alert(error.message || '채팅방을 만들지 못했습니다.');
            }
        });
    }
})();