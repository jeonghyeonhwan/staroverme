(() => {
    const logoutButton = document.getElementById('logoutButton');
    if (logoutButton) {
        logoutButton.addEventListener('click', async () => {
            const response = await fetch('/api/logout', {method: 'POST'});
            if (response.ok) {
                location.href = '/';
            }
        });
    }

    // 로그인한 회원의 닉네임 표시
    const headerNickname = document.getElementById('headerNickname');
    if (headerNickname) {
        fetch('/api/users/me')
            .then(response => response.ok ? response.json() : null)
            .then(user => {
                headerNickname.textContent = user?.nickname ?? '';
            })
            .catch(() => {});
    }

    const chatBadge = document.getElementById('chatBadge');
    if (!chatBadge) {
        return;
    }

    function loadChatBadge() {
        fetch('/api/chat-rooms')
            .then(response => response.ok ? response.json() : [])
            .then(chatRooms => {
                const unreadCount = chatRooms.reduce(
                    (sum, chatRoom) => sum + (chatRoom.unreadCount || 0),
                    0
                );
                chatBadge.textContent = unreadCount;
                chatBadge.hidden = unreadCount === 0;
            })
            .catch(() => {});
    }

    loadChatBadge();
    setInterval(loadChatBadge, 10000);
})();