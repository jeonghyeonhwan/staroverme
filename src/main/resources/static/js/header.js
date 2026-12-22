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

    const chatBadge = document.getElementById('chatBadge');
    if (!chatBadge) {
        return;
    }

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
})();