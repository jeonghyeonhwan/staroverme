const logoutButton = document.getElementById('logoutButton');

if (logoutButton) {
    logoutButton.addEventListener('click', async () => {
        const response = await fetch('/api/logout', {
            method: 'POST'
        });

        if (response.ok) {
            location.href = '/';
        }
    });
}