// CSRF-токен из cookie
const csrf = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
if (csrf) document.getElementById('csrf').value = decodeURIComponent(csrf[1]);

const timers = {};

function showAlert(id, message, autoHideMs) {
    const el = document.getElementById(id);

    if (el == null) {
        return;
    }

    const alertText = el.querySelector('.alert-text');

    if (alertText === null) {
        return;
    }

    alertText.textContent = message;
    el.hidden = false;
    clearTimeout(timers[id]);
    if (autoHideMs) timers[id] = setTimeout(() => hideAlert(id), autoHideMs);
}

function hideAlert(id) {
    clearTimeout(timers[id]);
    document.getElementById(id).hidden = true;
}

// крестики
document.querySelectorAll('[data-hide]').forEach(btn =>
    btn.addEventListener('click', () => hideAlert(btn.dataset.hide)));

// при вводе скрываем сообщение об ошибке
document.querySelectorAll('#login--username, #login--password').forEach(input =>
    input.addEventListener('input', () => hideAlert('login-error')));

// сообщения после редиректов Spring Security
const params = new URLSearchParams(location.search);
if (params.has('error')) {
    showAlert('login-error', 'Неверный email или пароль');
} else if (params.has('logout')) {
    showAlert('login-success', 'Вы успешно вышли из системы', 5000);
}

// чистим адрес, чтобы по F5 сообщение не появилось снова
if (params.has('error') || params.has('logout')) {
    history.replaceState(null, '', location.pathname);
}