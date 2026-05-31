const API_BASE = '';
let token = null;

const $ = id => document.getElementById(id);

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token && !options.noAuth) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(`${API_BASE}/api/v1${path}`, { ...options, headers });
  if (!res.ok) {
    const err = await res.text();
    throw new Error(`${res.status}: ${err}`);
  }
  return res.status === 204 ? null : res.json();
}

function toast(msg, type = 'success') {
  const t = $('toast');
  t.textContent = msg;
  t.className = `toast ${type} show`;
  setTimeout(() => t.classList.remove('show'), 3000);
}

async function getToken() {
  const username = $('username').value.trim();
  if (!username) return toast('Enter a username', 'error');
  try {
    const data = await api(`/auth/token?username=${encodeURIComponent(username)}`, { method: 'POST', noAuth: true });
    token = data.token;
    $('tokenOutput').textContent = token;
    $('tokenField').style.display = 'block';
    $('subscribeBtn').disabled = false;
    toast('Token generated successfully');
    loadSubscriptions();
  } catch (e) { toast(e.message, 'error'); }
}

function copyToken() {
  navigator.clipboard.writeText(token).then(() => toast('Token copied'));
}

async function loadPlans() {
  try {
    const plans = await api('/plans', { noAuth: true });
    $('plansContainer').innerHTML = '<div class="plan-cards">' + plans.map(p => `
      <div class="plan-card" data-plan="${p.name}" onclick="selectPlan('${p.name}')">
        <div class="plan-name">${p.name}</div>
        <div class="plan-price">$${p.price.toFixed(2)}<span>/${p.interval.toLowerCase()}</span></div>
        <div class="plan-interval">${p.currency}</div>
        ${p.trialDays ? `<div class="plan-trial">${p.trialDays}-day trial</div>` : ''}
        ${p.name === 'PRO' ? '<div class="popular-badge">Popular</div>' : ''}
      </div>
    `).join('') + '</div>';
    const sel = $('planSelect');
    sel.innerHTML = '<option value="">— Select plan —</option>' + plans.map(p =>
      `<option value="${p.name}">${p.name} — $${p.price.toFixed(2)}/${p.interval.toLowerCase()}</option>`
    ).join('');
  } catch (e) { toast('Failed to load plans: ' + e.message, 'error'); }
}

function selectPlan(name) {
  $('planSelect').value = name;
  document.querySelectorAll('.plan-card').forEach(c => c.classList.remove('active'));
  document.querySelector(`.plan-card[data-plan="${name}"]`)?.classList.add('active');
  $('subscribeBtn').disabled = false;
}

async function createSubscription() {
  const customerId = $('customerId').value.trim();
  const planType = $('planSelect').value;
  if (!customerId) return toast('Enter a customer ID', 'error');
  if (!planType) return toast('Select a plan', 'error');
  try {
    const sub = await api('/subscriptions', {
      method: 'POST',
      body: JSON.stringify({ customerId, planType, interval: 'MONTHLY' })
    });
    toast(`Subscription #${sub.id} created`);
    loadSubscriptions();
  } catch (e) { toast(e.message, 'error'); }
}

async function loadSubscriptions() {
  if (!token) return;
  const customerId = $('customerId').value.trim() || 'cus_001';
  try {
    const subs = await api(`/subscriptions?customerId=${encodeURIComponent(customerId)}`);
    const container = $('subscriptionsContainer');
    if (!subs.length) {
      container.innerHTML = `<div class="empty-state"><svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 013 3L7 19l-4 1 1-4L16.5 3.5z"/></svg><p>No subscriptions for <strong>${customerId}</strong></p></div>`;
      return;
    }
    container.innerHTML = subs.map(s => {
      const sc = s.status.toLowerCase();
      return `<div class="list-item">
        <div class="list-info">
          <div class="list-title">${s.customerId} · ${s.planType}</div>
          <div class="list-meta">ID: ${s.id}${s.trialEnd ? ' · Trial until ' + new Date(s.trialEnd).toLocaleDateString() : ''}</div>
        </div>
        <div class="list-badge ${sc}">${s.status}</div>
        <div class="list-actions">
          <button class="btn btn-secondary btn-sm" onclick="cancelSub(${s.id})">Cancel</button>
          <button class="btn btn-secondary btn-sm" onclick="loadInvoices(${s.id})">Invoices</button>
        </div>
      </div>`;
    }).join('');
  } catch (e) { toast(e.message, 'error'); }
}

async function cancelSub(id) {
  if (!confirm('Cancel subscription #' + id + '?')) return;
  try {
    await api(`/subscriptions/${id}/cancel`, { method: 'POST' });
    toast(`Subscription #${id} cancelled`);
    loadSubscriptions();
  } catch (e) { toast(e.message, 'error'); }
}

async function loadInvoices(subscriptionId) {
  try {
    const invoices = await api(`/invoices/subscription/${subscriptionId}`);
    const container = $('invoicesContainer');
    if (!invoices.length) {
      container.innerHTML = `<div class="empty-state"><svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg><p>No invoices for subscription #<strong>${subscriptionId}</strong></p></div>`;
      return;
    }
    container.innerHTML = invoices.map(inv => {
      const sc = inv.status.toLowerCase();
      return `<div class="list-item">
        <div class="list-info">
          <div class="list-title">Invoice #${inv.id}</div>
          <div class="list-meta">$${inv.amount.toFixed(2)} ${inv.currency} · ${inv.description || ''}</div>
        </div>
        <div class="list-badge ${sc}">${inv.status}</div>
      </div>`;
    }).join('');
    toast(`Loaded ${invoices.length} invoice(s)`);
  } catch (e) { toast(e.message, 'error'); }
}

async function checkStatus() {
  try {
    const res = await fetch(`${API_BASE}/api/v1/plans`);
    if (res.ok) {
      $('apiStatus').textContent = 'Connected';
      $('apiStatus').style.color = 'var(--accent)';
    } else throw new Error();
  } catch {
    $('apiStatus').textContent = 'Disconnected';
    $('apiStatus').style.color = 'var(--danger)';
  }
}

async function loadApiDocs() {
  try {
    const data = await api('/info', { noAuth: true });
    $('apiContainer').innerHTML = '<div class="endpoint-list">' + data.endpoints.map(e =>
      `<div class="endpoint-item">
        <span class="method-badge ${e.method.toLowerCase()}">${e.method}</span>
        <span class="endpoint-path">${e.path}</span>
        <span class="endpoint-desc">${e.summary}</span>
        ${e.auth ? '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;opacity:0.3"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0110 0v4"/></svg>' : ''}
      </div>`
    ).join('') + '</div>';
  } catch (e) { toast('Failed to load docs: ' + e.message, 'error'); }
}

checkStatus();
loadPlans();
loadApiDocs();
