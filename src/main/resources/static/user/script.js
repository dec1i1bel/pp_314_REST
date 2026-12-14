document.addEventListener('DOMContentLoaded', async () => {
    const response = await fetch('/api/user');
    if (!response.ok) {
        console.error('Не удалось получить пользователя', response.status);
        return;
    }
    const user = await response.json();
    const roles = user.roles.map(r => r.title).join(', ');
    document.getElementById('user-single-body').innerHTML = `
        <tr>
            <td>${user.userId}</td>
            <td>${user.name}</td>
            <td>${user.lastName}</td>
            <td>${user.age}</td>
            <td>${user.email}</td>
            <td>${roles}</td>
        </tr>`;
});