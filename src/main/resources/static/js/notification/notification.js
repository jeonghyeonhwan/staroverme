(() => {
    const button = document.getElementById('notificationButton');
    if (!button) {
        return;
    }

    const panel = document.getElementById('notificationPanel');
    const list = document.getElementById('notificationList');
    const badge = document.getElementById('notificationBadge');
    const readAllButton = document.getElementById('notificationReadAllButton');

    async function loadNotifications() {
        const response = await fetch('/notifications/all');
        if (!response.ok) {
            return;
        }

        const notifications = await response.json();
        const unreadCount = notifications.filter(n => !n.read).length;
        badge.textContent = unreadCount;
        badge.hidden = unreadCount === 0;

        list.innerHTML = '';
        if (notifications.length === 0) {
            list.innerHTML = '<p class="notification-empty">알림이 없습니다.</p>';
            return;
        }

        notifications.forEach(notification => {
            const item = document.createElement('button');
            item.type = 'button';
            item.className = 'notification-item' + (notification.read ? '' : ' unread');

            const message = document.createElement('span');
            message.textContent = notification.message;

            const time = document.createElement('time');
            time.textContent = notification.createdAt
                ? notification.createdAt.substring(0, 16).replace('T', ' ')
                : '';

            item.append(message, time);
            item.addEventListener('click', async () => {
                await fetch(`/notifications/${notification.notificationId}/read`, {
                    method: 'PATCH'
                });
                if ((notification.type === 'COMMENT' || notification.type === 'LIKE')
                    && notification.targetId) {
                    location.href = `/posts/${notification.targetId}`;
                } else {
                    loadNotifications();
                }
            });

            list.appendChild(item);
        });
    }

    button.addEventListener('click', () => {
        panel.hidden = !panel.hidden;
        if (!panel.hidden) {
            loadNotifications();
        }
    });

    readAllButton.addEventListener('click', async () => {
        await fetch('/notifications/read-all', {method: 'PATCH'});
        loadNotifications();
    });

    document.addEventListener('click', event => {
        if (!panel.hidden && !event.target.closest('.notification-wrap')) {
            panel.hidden = true;
        }
    });

    loadNotifications();
})();