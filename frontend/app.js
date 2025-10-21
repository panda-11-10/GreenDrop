const API_BASE = 'http://localhost:8080/api';
let authToken = localStorage.getItem('authToken') || '';
let currentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');

function setAuth(token, user) {
  authToken = token;
  currentUser = user;
  localStorage.setItem('authToken', token);
  localStorage.setItem('currentUser', JSON.stringify(user));
}

function clearAuth() {
  authToken = '';
  currentUser = null;
  localStorage.removeItem('authToken');
  localStorage.removeItem('currentUser');
}

async function api(path, options = {}) {
  const headers = options.headers || {};
  if (authToken) headers['Authorization'] = 'Bearer ' + authToken;
  const res = await fetch(API_BASE + path, {
    ...options,
    headers,
  });
  const text = await res.text();
  let json;
  try { json = text ? JSON.parse(text) : {}; } catch (e) { json = { raw: text }; }
  if (!res.ok) throw new Error(json.error || res.statusText);
  return json;
}

function show(id) { document.getElementById(id).classList.remove('hidden'); }
function hide(id) { document.getElementById(id).classList.add('hidden'); }

function renderState() {
  if (authToken && currentUser) {
    hide('auth'); show('app');
    document.getElementById('user-name').textContent = currentUser.displayName || currentUser.email;
    refreshBalance();
    loadLeaderboard();
  } else {
    show('auth'); hide('app');
  }
}

async function refreshBalance() {
  try {
    const data = await api('/wallet/me');
    document.getElementById('balance').textContent = data.balance;
  } catch (e) { console.warn(e); }
}

async function loadLeaderboard() {
  try {
    const data = await api('/leaderboard');
    const tbody = document.querySelector('#leaderboard tbody');
    tbody.innerHTML = '';
    data.forEach((row, idx) => {
      const tr = document.createElement('tr');
      tr.innerHTML = `<td>${idx+1}</td><td>${row.displayName || ''}</td><td>${row.email}</td><td>${row.points}</td>`;
      tbody.appendChild(tr);
    });
  } catch (e) { console.warn(e); }
}

window.addEventListener('DOMContentLoaded', () => {
  renderState();

  document.getElementById('login-btn').addEventListener('click', async () => {
    const email = document.getElementById('login-email').value.trim();
    const password = document.getElementById('login-password').value;
    const msg = document.getElementById('auth-msg');
    msg.textContent = '';
    try {
      const res = await api('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });
      setAuth(res.token, res.user);
      renderState();
    } catch (e) { msg.textContent = e.message; }
  });

  document.getElementById('register-btn').addEventListener('click', async () => {
    const email = document.getElementById('reg-email').value.trim();
    const password = document.getElementById('reg-password').value;
    const displayName = document.getElementById('reg-name').value.trim();
    const msg = document.getElementById('auth-msg');
    msg.textContent = '';
    try {
      const res = await api('/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password, displayName })
      });
      setAuth(res.token, res.user);
      renderState();
    } catch (e) { msg.textContent = e.message; }
  });

  document.getElementById('logout-btn').addEventListener('click', () => {
    clearAuth();
    renderState();
  });

  document.getElementById('upload-btn').addEventListener('click', async () => {
    const file = document.getElementById('file-input').files[0];
    const msg = document.getElementById('scan-result');
    msg.textContent = '';
    if (!file) { msg.textContent = 'Choose an image first.'; return; }
    const form = new FormData();
    form.append('image', file);
    try {
      const res = await api('/scan/upload', { method: 'POST', body: form });
      msg.textContent = `Detected ${res.material} (${res.size}), +${res.pointsAwarded} pts`;
      await refreshBalance();
      await loadLeaderboard();
    } catch (e) { msg.textContent = e.message; }
  });

  document.getElementById('redeem-btn').addEventListener('click', async () => {
    const points = parseInt(document.getElementById('redeem-points').value, 10) || 0;
    const msg = document.getElementById('redeem-result');
    msg.textContent = '';
    try {
      const res = await api('/wallet/redeem', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ points })
      });
      msg.textContent = `Redeemed ${res.redeemed} pts. New balance: ${res.newBalance}`;
      await refreshBalance();
      await loadLeaderboard();
    } catch (e) { msg.textContent = e.message; }
  });
});
