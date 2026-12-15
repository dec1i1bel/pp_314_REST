// Кэш: id -> пользователь (из последней загрузки списка) и список ролей
const usersById = new Map();
let rolesCache = [];

async function fetchUsers() {
    try {
        const response = await fetch('/api/admin/users', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        if (response.status === 401 || response.status === 403) {
            throw new Error("Нет доступа к API");
        }

        if (!response.ok) {
            throw new Error(`Ошибка сервера: ${response.status}: ${response.statusText}`);
        }

        return response.json();
    } catch (error) {
        console.log('Ошибка получения списка пользователей: ', error)
        throw error;
    }
}

function createActionCell(label, btnClass, modalSelector, userId) {
    const td = document.createElement('td');
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `btn ${btnClass} btn-sm`;
    btn.dataset.bsToggle = 'modal';
    btn.dataset.bsTarget = modalSelector;
    btn.dataset.userId = userId;
    btn.textContent = label;
    td.append(btn);
    return td;
}

async function renderUsers(users) {
    const tbody = document.getElementById('users-body');
    tbody.replaceChildren();
    usersById.clear();

    if (users.length === 0) {
        const tr = document.createElement('tr');
        const td = document.createElement('td');
        td.colSpan = 8;
        td.textContent = 'Пользователей нет';
        tr.append(td);
        tbody.append(tr);

        return;
    }

    for (const user of users) {
        usersById.set(Number(user.userId), user);

        const roleNames = [];
        for (const role of user.roles) {
            roleNames.push(role.title);
        }

        const rolesPrep = roleNames.join(', ');
        const tr = document.createElement('tr');

        for (const value of [
            user.userId,
            user.name,
            user.lastName,
            user.age,
            user.email,
            rolesPrep
        ]) {
            const td = document.createElement('td');
            // textContent защищает от XSS
            td.textContent = value;
            tr.append(td);
        }

        tr.append(createActionCell('Edit', 'btn-info', '#editModal', user.userId));
        tr.append(createActionCell('Delete', 'btn-danger', '#deleteModal', user.userId));
        tbody.append(tr);
    }
}

async function fetchRoles() {
    const response = await fetch('/api/admin/roles', {
        headers: {'Accept': 'application/json'},
    });
    if (!response.ok) {
        throw new Error(`Ошибка сервера: ${response.status}: ${response.statusText}`);
    }
    return response.json();
}

function fillRolesSelect(select, roles) {
    select.replaceChildren();
    for (const role of roles) {
        const option = document.createElement('option');
        option.value = role.roleId;
        option.textContent = role.title;
        select.append(option);
    }
}

async function renderRoles() {
    rolesCache = await fetchRoles();
    // Один и тот же список ролей нужен в форме создания и в форме редактирования
    fillRolesSelect(document.getElementById('new-user-form--roleIds'), rolesCache);
    fillRolesSelect(document.getElementById('edit-user-form--roleIds'), rolesCache);
}

async function createUser(payload) {
    const csrf = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    const response = await fetch('/api/admin/users', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': decodeURIComponent(csrf)
        },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        // Пытаемся достать текст ошибки из тела ответа, если сервер его прислал
        let details = '';
        try {
            const data = await response.json();
            details = data.message || data.error || '';
        } catch (e) {
            // тело не JSON — используем статус
        }
        throw new Error(details || `Ошибка сохранения: ${response.status} ${response.statusText}`);
    }
    return response.json();
}

function setStatus(boxId, message, isError) {
    const box = document.getElementById(boxId);
    if (box === null) {
        return;
    }
    box.textContent = message ?? '';
    box.classList.toggle('d-none', !message);
    box.classList.toggle('alert-danger', isError);
    box.classList.toggle('alert-success', !isError);
}

// Ошибка показывается над формой добавления
function setNewUserStatus(message) {
    setStatus('new-user-form--status', message, true);
}

// Успех показывается над таблицей, т.к. после добавления открывается вкладка со списком
function setListStatus(message) {
    setStatus('users-list--status', message, false);
}

async function updateUser(id, payload) {
    const csrf = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    const response = await fetch(`/api/admin/users/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': decodeURIComponent(csrf)
        },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        throw new Error(`Ошибка обновления: ${response.status}: ${response.statusText}`);
    }
    return response.json();
}

async function deleteUser(id) {
    const csrf = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    const response = await fetch(`/api/admin/users/${id}`, {
        method: 'DELETE',
        headers: {
            'X-XSRF-TOKEN': decodeURIComponent(csrf)
        },
    });

    if (!response.ok) {
        throw new Error(`Ошибка удаления: ${response.status}: ${response.statusText}`);
    }
    return response.json();
}

function hideModal(modalEl) {
    bootstrap.Modal.getOrCreateInstance(modalEl).hide();
}

function initNewUserForm() {
    const form = document.getElementById('new-user-form');

    if (form === null) {
        console.error('Форма #new-user-form не найдена: проверьте id у <form> в index.html');
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        setNewUserStatus(null);
        setListStatus(null);

        const ageValue = document.getElementById('new-user-form--age').value;

        const payload = {
            user: {
                name: document.getElementById('new-user-form--name').value.trim(),
                lastName: document.getElementById('new-user-form--lastName').value.trim(),
                age: ageValue === '' ? null : Number(ageValue),
                email: document.getElementById('new-user-form--email').value.trim(),
                password: document.getElementById('new-user-form--password').value,
            },
            roleIds: Array.from(document.getElementById('new-user-form--roleIds').selectedOptions)
                .map(option => Number(option.value)),
        };

        try {
            await createUser(payload);
            form.reset();
            // Обновляем таблицу без перезагрузки страницы и переходим на вкладку со списком
            await load();
            bootstrap.Tab.getOrCreateInstance(document.getElementById('tab-users-table')).show();
            setListStatus(`Пользователь ${payload.user.name} (${payload.user.email}) добавлен`);
        } catch (err) {
            console.error(err);
            setNewUserStatus(`Не удалось добавить пользователя: ${err.message}`);
        }
    });
}

function initEditModal() {
    const modalEl = document.getElementById('editModal');
    const form = document.getElementById('edit-user-form');

    if (modalEl === null || form === null) {
        console.error('Модальное окно #editModal или форма #edit-user-form не найдены в index.html');
        return;
    }

    // Заполняем форму данными того пользователя, по чьей кнопке открыли окно
    modalEl.addEventListener('show.bs.modal', (event) => {
        const user = usersById.get(Number(event.relatedTarget?.dataset.userId));
        if (!user) {
            event.preventDefault();
            return;
        }

        document.getElementById('edit-user-form--id').value = user.userId;
        document.getElementById('edit-user-form--name').value = user.name ?? '';
        document.getElementById('edit-user-form--lastName').value = user.lastName ?? '';
        document.getElementById('edit-user-form--age').value = user.age ?? '';
        document.getElementById('edit-user-form--email').value = user.email ?? '';
        document.getElementById('edit-user-form--password').value = '';

        const userRoleIds = new Set(user.roles.map(role => Number(role.roleId)));
        for (const option of document.getElementById('edit-user-form--roleIds').options) {
            option.selected = userRoleIds.has(Number(option.value));
        }
    });

    form.addEventListener('submit', async (event) => {
        event.preventDefault();

        const id = document.getElementById('edit-user-form--id').value;
        const ageValue = document.getElementById('edit-user-form--age').value;
        const password = document.getElementById('edit-user-form--password').value;

        const payload = {
            user: {
                name: document.getElementById('edit-user-form--name').value.trim(),
                lastName: document.getElementById('edit-user-form--lastName').value.trim(),
                age: ageValue === '' ? null : Number(ageValue),
                email: document.getElementById('edit-user-form--email').value.trim(),
                // пустой пароль = «не менять»
                password: password === '' ? null : password,
            },
            roleIds: Array.from(document.getElementById('edit-user-form--roleIds').selectedOptions)
                .map(option => Number(option.value)),
        };

        try {
            await updateUser(id, payload);
            hideModal(modalEl);
            await load();
        } catch (err) {
            console.error(err);
            alert('Не удалось обновить пользователя');
        }
    });
}

function initDeleteModal() {
    const modalEl = document.getElementById('deleteModal');
    const form = document.getElementById('delete-user-form');

    if (modalEl === null || form === null) {
        console.error('Модальное окно #deleteModal или форма #delete-user-form не найдены в index.html');
        return;
    }

    modalEl.addEventListener('show.bs.modal', (event) => {
        const user = usersById.get(Number(event.relatedTarget?.dataset.userId));
        if (!user) {
            event.preventDefault();
            return;
        }

        document.getElementById('delete-user-form--id').value = user.userId;
        document.getElementById('delete-user-form--name').value = user.name ?? '';
        document.getElementById('delete-user-form--lastName').value = user.lastName ?? '';
        document.getElementById('delete-user-form--age').value = user.age ?? '';
        document.getElementById('delete-user-form--email').value = user.email ?? '';
        fillRolesSelect(document.getElementById('delete-user-form--roles'), user.roles);
    });

    form.addEventListener('submit', async (event) => {
        event.preventDefault();

        const id = document.getElementById('delete-user-form--id').value;

        try {
            await deleteUser(id);
            hideModal(modalEl);
            await load();
        } catch (err) {
            console.error(err);
            alert('Не удалось удалить пользователя');
        }
    });
}

async function load() {
    try {
        const users = await fetchUsers();
        await renderUsers(users);
    } catch (err) {
        console.error(err);
    }
}

async function init() {
    initNewUserForm();
    initEditModal();
    initDeleteModal();
    try {
        await renderRoles();
    } catch (err) {
        console.error('Ошибка получения списка ролей: ', err);
    }
    await load();
}

document.addEventListener("DOMContentLoaded", () => {
    init();
});
