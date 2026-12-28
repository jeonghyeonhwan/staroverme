(() => {
    const button = document.getElementById('notificationButton');
    if (!button) {
        return;
    }

    const panel = document.getElementById('notificationPanel');
    const list = document.getElementById('notificationList');
    const badge = document.getElementById('notificationBadge');
    const readAllButton = document.getElementById('notificationReadAllButton');
    const tabs = document.querySelectorAll('[data-notification-tab]');

    let notifications = [];
    let currentTab = 'all';

    function renderNotifications() {
        const unreadCount = notifications.filter(n => !n.read).length;
        badge.textContent = unreadCount;
        badge.hidden = unreadCount === 0;

        const visible = currentTab === 'unread'
            ? notifications.filter(n => !n.read)
            : notifications;

        list.innerHTML = '';
        if (visible.length === 0) {
            list.innerHTML = '<p class="notification-empty">알림이 없습니다.</p>';
            return;
        }

        visible.forEach(notification => {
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
                } else if (notification.type === 'SPOT' && notification.targetId) {
                    location.href = `/spots/${notification.targetId}`;
                } else {
                    loadNotifications();
                }
            });

            list.appendChild(item);
        });
    }

    async function loadNotifications() {
        const response = await fetch('/notifications/all');
        if (!response.ok) {
            return;
        }

        notifications = await response.json();
        renderNotifications();
    }

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            currentTab = tab.dataset.notificationTab;
            tabs.forEach(other => {
                other.classList.toggle('active', other === tab);
            });
            renderNotifications();
        });
    });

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

    const eventSource = new EventSource('/subscribe');
    // 연결될 때마다(재연결 포함) 서버가 connect 를 보내므로, 끊긴 사이 놓친 알림까지 다시 불러옴
    eventSource.addEventListener('connect', () => {
        loadNotifications();
    });
    eventSource.addEventListener('notification', () => {
        loadNotifications();
    });

    loadNotifications();
})();