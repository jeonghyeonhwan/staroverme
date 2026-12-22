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
    list.innerHTML = '';

    chatRooms.forEach(chatRoom => {
        const item = document.createElement('div');
        item.className = 'chat-room-item';

        const avatar = document.createElement('div');
        avatar.className = 'chat-avatar';

        const summary = document.createElement('div');
        summary.className = 'chat-room-summary';

        const top = document.createElement('div');
        top.className = 'chat-room-summary-top';

        const nickname = document.createElement('strong');
        nickname.textContent = chatRoom.targetNickname;

        const time = document.createElement('time');
        time.textContent = chatRoom.lastMessageAt
            ? chatRoom.lastMessageAt.substring(11, 16)
            : '';

        const lastMessage = document.createElement('p');
        lastMessage.textContent = chatRoom.lastMessageContent || '메시지 없음';

        top.append(nickname, time);
        summary.append(top, lastMessage);
        item.append(avatar, summary);

        item.addEventListener('click', () => {
            document.querySelectorAll('.chat-room-item').forEach(el => {
                el.classList.remove('active');
            });
            item.classList.add('active');
            selectedRoom = chatRoom;
            document.getElementById('targetNickname').textContent =
                chatRoom.targetNickname;
            loadMessages();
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

loadChatRooms();