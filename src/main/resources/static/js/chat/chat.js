let selectedRoom = null;
let subscription = null;

const client = new StompJs.Client({
    webSocketFactory: () => new SockJS('/ws'),
    reconnectDelay: 5000,
    onConnect: () => {
        if (selectedRoom) {
            subscribeRoom();
        }
    }
});

client.activate();

function subscribeRoom() {
    if (subscription) {
        subscription.unsubscribe();
    }

    subscription = client.subscribe(
        '/topic/chat-rooms.' + selectedRoom.chatRoomId,
        message => {
            appendMessage(JSON.parse(message.body));
            const messageList = document.getElementById('messageList');
            messageList.scrollTop = messageList.scrollHeight;
        }
    );
}

async function loadChatRooms() {
    const list = document.getElementById('chatRoomList');

    const response = await fetch('/api/chat-rooms');
    if (!response.ok) {
        return;
    }

    const chatRooms = await response.json();
    chatRooms.sort((a, b) =>
        (b.lastMessageAt || '').localeCompare(a.lastMessageAt || '')
    );
    list.innerHTML = '';

    chatRooms.forEach(chatRoom => {
        const item = document.createElement('div');
        item.className = 'chat-room-item';
        item.dataset.chatRoomId = chatRoom.chatRoomId;
        if (selectedRoom && selectedRoom.chatRoomId === chatRoom.chatRoomId) {
            item.classList.add('active');
        }

        const avatar = document.createElement('div');
        avatar.className = 'chat-avatar';
        avatar.addEventListener('click', event => {
            event.stopPropagation();
            location.href = '/users/' + chatRoom.targetUserId;
        });

        const summary = document.createElement('div');
        summary.className = 'chat-room-summary';

        const top = document.createElement('div');
        top.className = 'chat-room-summary-top';

        const nickname = document.createElement('strong');
        nickname.textContent = chatRoom.targetNickname;
        nickname.addEventListener('click', event => {
            event.stopPropagation();
            location.href = '/users/' + chatRoom.targetUserId;
        });

        const time = document.createElement('time');
        time.textContent = chatRoom.lastMessageAt
            ? chatRoom.lastMessageAt.substring(11, 16)
            : '';

        const bottom = document.createElement('div');
        bottom.className = 'chat-room-summary-bottom';

        const lastMessage = document.createElement('p');
        lastMessage.textContent = chatRoom.lastMessageContent || '메시지 없음';

        bottom.appendChild(lastMessage);
        if (chatRoom.unreadCount > 0) {
            const unread = document.createElement('span');
            unread.className = 'unread-count';
            unread.textContent = chatRoom.unreadCount;
            bottom.appendChild(unread);
        }

        top.append(nickname, time);
        summary.append(top, bottom);
        item.append(avatar, summary);

        item.addEventListener('click', async () => {
            document.querySelectorAll('.chat-room-item').forEach(el => {
                el.classList.remove('active');
            });
            item.classList.add('active');
            selectedRoom = chatRoom;
            document.getElementById('targetNickname').textContent =
                chatRoom.targetNickname;
            document.getElementById('profileLink').href =
                '/users/' + chatRoom.targetUserId;
            await loadMessages();
            loadChatRooms();
            if (client.connected) {
                subscribeRoom();
            }
        });

        list.appendChild(item);
    });
}

async function loadMessages() {
    const messageList = document.getElementById('messageList');
    messageList.innerHTML = '';

    const response = await fetch(
        '/api/chat-rooms/' + selectedRoom.chatRoomId + '/messages'
    );
    if (!response.ok) {
        return;
    }

    const messages = await response.json();
    messages.forEach(appendMessage);
    messageList.scrollTop = messageList.scrollHeight;
}

function appendMessage(message) {
    const messageList = document.getElementById('messageList');

    const row = document.createElement('div');
    row.className = 'message-row';
    if (message.senderId !== selectedRoom.targetUserId) {
        row.classList.add('mine');
    }

    const wrap = document.createElement('div');

    const bubble = document.createElement('div');
    bubble.className = 'message-bubble';
    bubble.textContent = message.content;

    const meta = document.createElement('div');
    meta.className = 'message-meta';
    meta.textContent = message.sentAt
        ? message.sentAt.substring(11, 16)
        : '';

    wrap.append(bubble, meta);
    row.appendChild(wrap);
    messageList.appendChild(row);
}

document.getElementById('messageForm').addEventListener('submit', event => {
    event.preventDefault();

    const input = document.getElementById('messageInput');
    const content = input.value.trim();
    if (!selectedRoom || !content) {
        return;
    }

    client.publish({
        destination: '/app/chat.send',
        body: JSON.stringify({
            chatRoomId: selectedRoom.chatRoomId,
            content: content
        })
    });

    input.value = '';
});

loadChatRooms().then(() => {
    const roomId = new URLSearchParams(location.search).get('roomId');
    if (!roomId) {
        return;
    }

    document.querySelectorAll('.chat-room-item').forEach(item => {
        if (item.dataset.chatRoomId === roomId) {
            item.click();
        }
    });
});

document.getElementById('targetAvatar').addEventListener('click', () => {
    if (selectedRoom) {
        location.href = '/users/' + selectedRoom.targetUserId;
    }
});

document.getElementById('targetNickname').addEventListener('click', () => {
    if (selectedRoom) {
        location.href = '/users/' + selectedRoom.targetUserId;
    }
});