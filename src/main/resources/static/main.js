async function api(path, opts = {}) {
  const res = await fetch(path, { credentials: 'include', ...opts });
  const text = await res.text();
  let data;
  try { data = JSON.parse(text); } catch { data = text; }
  if (!res.ok) throw new Error(typeof data === 'string' ? data : JSON.stringify(data));
  return data;
}

function qs(id){ return document.getElementById(id); }

async function refreshBalance(){
  try {
    const data = await api('/api/wallet/balance');
    qs('points').textContent = data.points;
    qs('wallet-section').classList.remove('hidden');
    qs('scan-section').classList.remove('hidden');
  } catch {
    qs('wallet-section').classList.add('hidden');
    qs('scan-section').classList.add('hidden');
  }
}

async function loadLeaderboard(){
  try {
    const list = await api('/api/leaderboard');
    const tbody = document.querySelector('#leaderboard tbody');
    tbody.innerHTML = '';
    list.forEach(row => {
      const tr = document.createElement('tr');
      const email = document.createElement('td'); email.textContent = row.email; tr.appendChild(email);
      const pts = document.createElement('td'); pts.textContent = row.points; tr.appendChild(pts);
      tbody.appendChild(tr);
    });
  } catch(e) {
    console.error('Failed to load leaderboard', e.message);
  }
}

async function handleAuth(path){
  const email = qs('email').value.trim();
  const password = qs('password').value;
  qs('auth-msg').textContent = '';
  try {
    const res = await api('/api/auth/' + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });
    qs('auth-msg').textContent = `Welcome, ${res.email}`;
    await refreshBalance();
    await loadLeaderboard();
  } catch(e) {
    qs('auth-msg').textContent = e.message;
  }
}

async function logout(){
  try { await api('/api/auth/logout', { method: 'POST' }); } catch {}
  qs('wallet-section').classList.add('hidden');
  qs('scan-section').classList.add('hidden');
  await loadLeaderboard();
}

async function upload(){
  const fileInput = qs('file');
  if (!fileInput.files[0]) { qs('scan-result').textContent = 'Please choose an image.'; return; }
  const form = new FormData();
  form.append('file', fileInput.files[0]);
  qs('scan-result').textContent = '';
  try {
    const res = await api('/api/scan', { method: 'POST', body: form });
    qs('scan-result').textContent = `Detected ${res.size} ${res.material}. +${res.points} points. New balance: ${res.newBalance}`;
    qs('points').textContent = res.newBalance;
    await loadLeaderboard();
  } catch(e) {
    qs('scan-result').textContent = e.message;
  }
}

async function redeem(){
  const amount = parseInt(qs('redeem-amount').value, 10) || 0;
  qs('wallet-msg').textContent = '';
  try {
    const res = await api('/api/wallet/redeem', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ amount })
    });
    qs('wallet-msg').textContent = `Redeemed ${amount} points. New balance: ${res.newBalance}`;
    qs('points').textContent = res.newBalance;
    await loadLeaderboard();
  } catch(e) {
    qs('wallet-msg').textContent = e.message;
  }
}

qs('btn-register').addEventListener('click', () => handleAuth('register'));
qs('btn-login').addEventListener('click', () => handleAuth('login'));
qs('btn-logout').addEventListener('click', logout);
qs('btn-upload').addEventListener('click', upload);
qs('btn-redeem').addEventListener('click', redeem);

refreshBalance();
loadLeaderboard();
