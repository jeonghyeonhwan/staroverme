(() => {
    const button = document.getElementById('notificationButton');
    if (!button) {
        return;
    }

    const panel = document.getElementById('notificationPanel');
    const list = document.getElementById('notificationList');
    const badge = document.getElementById('notificationBadge');
    const readAllButton = document.getElementById('notificationReadAllButton');
    const deleteAllButton = document.getElementById('notificationDeleteAllButton');
    const menu = document.getElementById('notificationMenu');
    const deleteButton = document.getElementById('notificationDeleteButton');
    const tabs = document.querySelectorAll('[data-notification-tab]');

    let notifications = [];
    let currentTab = 'all';
    let menuNotificationId = null;     // 우클릭한 알림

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
            item.className = 'notification-item' + (notification.read ? ' read' : ' unread');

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

            item.addEventListener('contextmenu', event => {
                event.preventDefault();
                openMenu(notification.notificationId, event.clientX, event.clientY);
            });

            list.appendChild(item);
        });
    }

    // 우클릭한 위치에 삭제 메뉴 표시 (화면 밖으로 나가지 않게 제한)
    function openMenu(notificationId, x, y) {
        menuNotificationId = notificationId;
        menu.hidden = false;
        menu.style.left = `${Math.min(x, window.innerWidth - menu.offsetWidth - 8)}px`;
        menu.style.top = `${Math.min(y, window.innerHeight - menu.offsetHeight - 8)}px`;
    }

    function closeMenu() {
        menu.hidden = true;
        menuNotificationId = null;
    }

    async function deleteNotifications(url) {
        try {
            const response = await fetch(url, {method: 'DELETE'});
            if (!response.ok) {
                throw new Error(`알림 삭제 실패 : ${response.status}`);
            }
        } catch (error) {
            console.error(error);
            alert('알림을 삭제하지 못했습니다. 다시 시도해 주세요.');
        }
        loadNotifications();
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

    deleteButton.addEventListener('click', () => {
        deleteNotifications(`/notifications/${menuNotificationId}`);
    });

    deleteAllButton.addEventListener('click', () => {
        if (notifications.length === 0 || !confirm('안 읽은 알림까지 모두 삭제할까요?')) {
            return;
        }
        deleteNotifications('/notifications/all');
    });

    list.addEventListener('scroll', closeMenu);
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape') {
            closeMenu();
        }
    });

    document.addEventListener('click', event => {
        closeMenu();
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