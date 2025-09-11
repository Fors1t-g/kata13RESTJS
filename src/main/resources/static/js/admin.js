const apiBase = '/springboot/api';
const usersUrl = `${apiBase}/users`;
const rolesUrl = `${apiBase}/roles`;

let rolesCache = [];
let editingId = null;

async function fetchJson(url, opts = {}) {
    const r = await fetch(url, opts);
    if (!r.ok) {
        const t = await r.text().catch(() => '');
        throw new Error(`HTTP ${r.status} ${r.statusText} ${t}`);
    }
    if (r.status === 204) return null;
    return r.json();
}

async function loadRoles() {
    if (rolesCache.length) return rolesCache;
    rolesCache = await fetchJson(rolesUrl);
    return rolesCache;
}

function renderUsers(list) {
    const tbody = document.getElementById('users-body');
    tbody.innerHTML = '';
    list.forEach(u => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
      <td>${u.id}</td>
      <td>${u.name ?? ''}</td>
      <td>${u.username ?? ''}</td>
      <td>${u.age ?? ''}</td>
      <td>${u.email ?? ''}</td>
      <td>${(u.roles || []).join(' ')}</td>
      <td><button class="btn btn-info btn-sm" data-action="edit" data-id="${u.id}">Edit</button></td>
      <td><button class="btn btn-danger btn-sm" data-action="delete" data-id="${u.id}">Delete</button></td>
    `;
        tbody.appendChild(tr);
    });
}

async function loadUsers() {
    const list = await fetchJson(usersUrl);
    renderUsers(list);
}

function toggleModal(show) {
    const el = document.getElementById('userModal');
    if (!el) return;
    if (show) {
        $(el).modal('show');
    } else {
        $(el).modal('hide');
    }
}

function readForm() {
    const form = document.getElementById('user-form');
    const formData = new FormData(form);
    const roles = [];
    const rolesSelect = document.getElementById('role-select');
    for (const opt of rolesSelect.options) {
        if (opt.selected) roles.push(opt.value);
    }
    return {
        username: formData.get('username') || '',
        password: formData.get('password') || '',
        name: formData.get('name') || '',
        email: formData.get('email') || '',
        age: formData.get('age') ? Number(formData.get('age')) : null,
        roles
    };
}

function fillForm(user) {
    document.getElementById('form-title').textContent = user ? 'Edit user' : 'Add new user';
    document.getElementById('username').value = user?.username ?? '';
    document.getElementById('password').value = '';
    document.getElementById('name').value = user?.name ?? '';
    document.getElementById('email').value = user?.email ?? '';
    document.getElementById('age').value = user?.age ?? '';
}

async function fillRolesSelect(selected = []) {
    const all = await loadRoles();
    const select = document.getElementById('role-select');
    select.innerHTML = '';
    all.forEach(r => {
        const opt = document.createElement('option');
        opt.value = r.name;
        opt.textContent = r.name;
        if (selected.includes(r.name)) opt.selected = true;
        select.appendChild(opt);
    });
}

async function openCreate() {
    editingId = null;
    fillForm(null);
    await fillRolesSelect([]);
    toggleModal(true);
}

async function openEdit(id) {
    editingId = id;
    const user = await fetchJson(`${usersUrl}/${id}`);
    fillForm(user);
    await fillRolesSelect(user.roles || []);
    toggleModal(true);
}

async function submitForm(e) {
    e.preventDefault();
    const body = JSON.stringify(readForm());
    const headers = { 'Content-Type': 'application/json' };
    if (editingId) {
        await fetchJson(`${usersUrl}/${editingId}`, { method: 'PUT', headers, body });
    } else {
        await fetchJson(usersUrl, { method: 'POST', headers, body });
    }
    toggleModal(false);
    await loadUsers();
}

async function deleteUser(id) {
    await fetchJson(`${usersUrl}/${id}`, { method: 'DELETE' });
    await loadUsers();
}

function bindEvents() {
    document.getElementById('open-create').addEventListener('click', openCreate);
    document.getElementById('user-form').addEventListener('submit', submitForm);
    document.getElementById('users-table').addEventListener('click', async e => {
        const btn = e.target.closest('button[data-action]');
        if (!btn) return;
        const id = Number(btn.dataset.id);
        if (btn.dataset.action === 'edit') {
            openEdit(id);
        } else if (btn.dataset.action === 'delete') {
            if (confirm('Delete user?')) await deleteUser(id);
        }
    });
}

document.addEventListener('DOMContentLoaded', async () => {
    bindEvents();
    await loadUsers();
});
