const API = '/resolveit';
const STATUS = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];
const PRI = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
const $ = s => document.querySelector(s);
const dlg = $('#dlg');
const TOAST = document.getElementById('toast');

let token = localStorage.getItem('rt');
let me = null, tab = 'home', page = 0, filter = '', mode = 'login', cache = {};
let q = '', fs = '', fp = '', cur = [], mkExtra = () => '', emptyMsg = '', allRows = [], lastTab = '';

const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const opts = (a, sel) => a.map(x => `<option ${x === sel ? 'selected' : ''}>${x}</option>`).join('');
const badge = s => `<span class="b s-${s}">${s.replace('_', ' ')}</span>`;

function toast(msg, err) {
  const t = TOAST;
  (dlg.open ? dlg : document.body).appendChild(t);
  t.textContent = msg;
  t.className = err ? 'err' : '';
  t.style.display = 'block';
  clearTimeout(toast.t);
  toast.t = setTimeout(() => t.style.display = 'none', 3500);
}

function parse(t) {
  try {
    const p = JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return { email: p.sub, role: p.role, exp: p.exp };
  } catch { return null; }
}

function setToken(t) {
  token = t;
  localStorage.setItem('rt', t);
  me = parse(t);
  tab = localStorage.getItem('rstart') || 'home'; page = 0; filter = '';
  render();
}

function logout() {
  token = null; me = null;
  localStorage.removeItem('rt');
  render();
}

async function api(path, method = 'GET', body) {
  const r = await fetch(API + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) },
    body: body ? JSON.stringify(body) : undefined
  });
  let d = null;
  try { d = await r.json(); } catch {}
  if (!r.ok) {
    if (r.status === 401 && token) { logout(); throw new Error('Session expired. Sign in again.'); }
    throw new Error(d?.message || (r.status === 403 ? 'You do not have access to this.' : 'Request failed (' + r.status + ')'));
  }
  return d;
}

function modal(title, fields, onOk) {
  dlg.innerHTML = `<form><h3>${title}</h3><div class="form">${fields}</div>
    <div class="row"><button type="button" class="ghost" onclick="dlg.close()">Cancel</button><button class="btn">Save</button></div></form>`;
  dlg.querySelector('form').onsubmit = async e => {
    e.preventDefault();
    try { await onOk(Object.fromEntries(new FormData(e.target))); dlg.close(); }
    catch (x) { toast(x.message, 1); }
  };
  dlg.showModal();
}

/* ---------- auth ---------- */
const authView = () => `<div class="card auth">
  <h2>${mode === 'login' ? 'Sign in' : 'Create account'}</h2>
  <form class="form" onsubmit="auth(event)" style="margin-top:14px">
    ${mode === 'login' ? '' : `<label>Full name<input name="fullName" required minlength="3" maxlength="50"></label>
    <label>Phone<input name="phone" required pattern="[0-9]{10}" placeholder="10 digits"></label>`}
    <label>Email<input name="email" type="email" required></label>
    <label>Password<input name="password" type="password" required ${mode === 'login' ? '' : 'minlength="8" maxlength="20"'}></label>
    <button class="btn">${mode === 'login' ? 'Sign in' : 'Create account'}</button>
  </form>
  <p class="mu">${mode === 'login' ? 'New to ResolveIt?' : 'Already registered?'}
    <a href="#" onclick="mode=mode==='login'?'register':'login';render();return false">${mode === 'login' ? 'Create an account' : 'Sign in'}</a></p>
</div>`;

async function auth(e) {
  e.preventDefault();
  const b = Object.fromEntries(new FormData(e.target));
  try {
    if (mode === 'register') {
      await api('/registeruser', 'POST', b);
      toast('Account created. Sign in to continue.');
      mode = 'login';
      return render();
    }
    const d = await api('/login', 'POST', b);
    setToken(d.token);
  } catch (x) { toast(x.message, 1); }
}

/* ---------- views ---------- */
const age = t => {
  const d = Math.floor((Date.now() - new Date(t.createdAt)) / 864e5);
  const act = t.status === 'OPEN' || t.status === 'IN_PROGRESS';
  const txt = d < 1 ? 'Opened today' : d + (d === 1 ? ' day old' : ' days old');
  return `<span class="${act && d >= overdueDays() ? 'old' : ''}" title="${new Date(t.createdAt).toLocaleString()}">${txt}</span>`;
};
const card = (t, extra = '') => (cache[t.id] = t, `<div class="card">
  <div class="top"><h4>#${t.id} ${esc(t.title)}</h4>${badge(t.status)}</div>
  <p>${esc(t.description)}</p>
  <div class="meta"><span class="b p-${t.priority}">${t.priority}</span>
    <span>Raised by ${esc(t.createdByEmail)}</span>
    <span>${t.assignedToEmail ? 'Agent: ' + esc(t.assignedToEmail) : 'Not assigned yet'}</span>
    ${age(t)}${t.incidentTitle ? `<span class="b s-IN_PROGRESS">Incident: ${esc(t.incidentTitle)}</span>` : ''}</div>${extra}</div>`);

const match = t => (!q || (t.id + ' ' + t.title + ' ' + t.description).toLowerCase().includes(q.toLowerCase()))
  && (!fs || t.status === fs) && (!fp || t.priority === fp);
const listHtml = () => {
  const l = cur.filter(match);
  return l.length ? l.map(t => card(t, mkExtra(t))).join('')
    : `<p class="mu">${cur.length ? 'No tickets match your filters.' : emptyMsg}</p>`;
};
const paint = () => { $('#tl').innerHTML = listHtml(); };
const tools = () => `<div class="tools">
  <input type="search" placeholder="Search by title, text or ID" value="${esc(q)}" oninput="q=this.value;paint()" aria-label="Search tickets">
  <select onchange="fs=this.value;paint()" aria-label="Filter by status"><option value="">All statuses</option>${STATUS.map(s => `<option ${s === fs ? 'selected' : ''}>${s}</option>`).join('')}</select>
  <select onchange="fp=this.value;paint()" aria-label="Filter by priority"><option value="">All priorities</option>${PRI.map(s => `<option ${s === fp ? 'selected' : ''}>${s}</option>`).join('')}</select></div>`;

let arts = [], kq = '', kc = '', sugT, outages = [];
const kbMatch = a => (!kq || (a.title + ' ' + a.content + ' ' + a.category).toLowerCase().includes(kq.toLowerCase()))
  && (!kc || a.category === kc);
const kbList = () => {
  const l = arts.filter(kbMatch);
  return l.length ? l.map(a => `<div class="card">
    <div class="top"><h4>${esc(a.title)}</h4><span class="b p-LOW">${esc(a.category)}</span></div>
    <p class="mu">${esc(a.content.slice(0, 140))}${a.content.length > 140 ? '…' : ''}</p>
    <div class="row"><button class="ghost" onclick="readArticle(${a.id})">Read</button>
    ${me.role !== 'EMPLOYEE' ? `<button class="ghost" onclick="editArticle(${a.id})">Edit</button>` : ''}
    ${me.role === 'ADMIN' ? `<button class="ghost" onclick="deleteArticle(${a.id})">Delete</button>` : ''}</div></div>`).join('')
    : '<p class="mu">No articles found.</p>';
};
const kbPaint = () => { $('#kl').innerHTML = kbList(); };

const views = {
  async home() {
    const R = me.role;
    const list = R === 'ADMIN'
      ? (await Promise.all(STATUS.map(s => api('/admin/tickets/filter?status=' + s)))).flat()
      : await api(R === 'AGENT' ? '/agent/tickets' : '/employee/tickets');
    const n = s => list.filter(t => t.status === s).length;
    const active = t => t.status === 'OPEN' || t.status === 'IN_PROGRESS';
    const urgent = list.filter(t => active(t) && (t.priority === 'HIGH' || t.priority === 'CRITICAL')).length;
    const unassigned = list.filter(t => active(t) && !t.assignedToEmail).length;
    const tile = (label, v, cls = '') => `<div class="tile ${cls}"><div class="num">${v}</div><div class="mu">${label}</div></div>`;
    const total = list.length || 1;
    const stack = STATUS.map(s => `<i class="s-${s}" style="width:${n(s) / total * 100}%" title="${s}: ${n(s)}"></i>`).join('');
    const scope = { ADMIN: 'all tickets in the system', AGENT: 'tickets assigned to you', EMPLOYEE: 'tickets you have raised' }[R];
    const queue = R === 'ADMIN' ? ['all', 'Manage tickets'] : R === 'AGENT' ? ['assigned', 'Open my queue'] : null;
    const recent = [...list].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).slice(0, 5);
    const go = R === 'ADMIN' ? 'all' : R === 'AGENT' ? 'assigned' : 'mine';
    return `<div class="hero"><div><h2>Welcome back</h2><div class="mu">Showing ${scope}.</div></div>
      <div class="row" style="margin:0"><button class="btn" onclick="newTicket()">New ticket</button>
      ${queue ? `<button class="ghost" onclick="tab='${queue[0]}';render()">${queue[1]}</button>` : ''}</div></div>
      <div class="tiles">${tile('Total', list.length)}${tile('Open', n('OPEN'))}${tile('In progress', n('IN_PROGRESS'))}
        ${tile('Resolved', n('RESOLVED'))}${tile('Closed', n('CLOSED'))}${tile('High priority, active', urgent, urgent ? 'crit' : '')}
        ${R === 'ADMIN' ? tile('Waiting for an agent', unassigned, unassigned ? 'warn' : '') : ''}</div>
      <div class="card"><h4>Status breakdown</h4><div class="stack">${stack}</div></div>
      <div class="card"><h4>Recent tickets</h4>${recent.length ? recent.map(t => `<div class="rl" onclick="tab='${go}';render()">
        <span>#${t.id} ${esc(t.title)}</span><span class="meta">${badge(t.status)}<span class="b p-${t.priority}">${t.priority}</span></span></div>`).join('')
        : '<p class="mu">Nothing here yet. Raise a ticket to get started.</p>'}</div>`;
  },

  async kb() {
    arts = await api('/knowledge');
    const cats = [...new Set(arts.map(a => a.category))].sort();
    return `<div class="bar"><h2>Help center</h2>${me.role !== 'EMPLOYEE' ? '<button class="btn" onclick="newArticle()">New article</button>' : ''}</div>
      <div class="tools"><input type="search" placeholder="Search articles" value="${esc(kq)}" oninput="kq=this.value;kbPaint()" aria-label="Search articles">
      <select onchange="kc=this.value;kbPaint()" aria-label="Category"><option value="">All categories</option>${cats.map(c => `<option ${c === kc ? 'selected' : ''}>${esc(c)}</option>`).join('')}</select></div>
      <div id="kl">${kbList()}</div>`;
  },

  ai() {
    return `<div class="bar"><h2>AI insights</h2></div>
      <div class="card"><h4>Outage detector</h4>
        <p class="mu">Groups tickets from the last 24 hours that describe the same problem.</p>
        <div class="row"><button class="btn" onclick="scanOutages()">Scan now</button></div><div id="out"></div></div>
      <div class="card"><h4>Ask your data</h4>
        <form class="row" onsubmit="askData(event)"><input name="q" required maxlength="300" placeholder="How many critical tickets did we resolve last week?"><button class="btn">Ask</button></form>
        <div id="ans"></div></div>
      <div class="card"><h4>Shift handover</h4>
        <p class="mu">A short note on the last 12 hours of activity.</p>
        <div class="row"><button class="btn" onclick="handover()">Write handover note</button></div><div id="ho"></div></div>`;
  },

  async mine() {
    cur = await api('/employee/tickets');
    emptyMsg = 'You have no tickets. Create one to get help.';
    mkExtra = t => `<div class="row">${t.status === 'OPEN' ? `<button class="ghost" onclick="editTicket(${t.id})">Edit</button>` : ''}<button class="ghost" onclick="openComments(${t.id})">Comments</button></div>`;
    return `<div class="bar"><h2>My tickets</h2><button class="btn" onclick="newTicket()">New ticket</button></div>${tools()}<div id="tl">${listHtml()}</div>`;
  },

  async assigned() {
    cur = await api('/agent/tickets');
    emptyMsg = 'No tickets are assigned to you yet.';
    mkExtra = t => `<div class="row"><select id="st${t.id}" style="width:auto">${opts(STATUS, t.status)}</select>
      <button class="btn" onclick="setStatus(${t.id})">Update status</button><button class="ghost" onclick="openComments(${t.id})">Comments</button>${t.status === 'RESOLVED' || t.status === 'CLOSED' ? `<button class="ghost" onclick="draftArticle(${t.id})">Draft article</button>` : ''}</div>`;
    return `<div class="bar"><h2>Assigned to me</h2></div>${tools()}<div id="tl">${listHtml()}</div>`;
  },

  async all() {
    let list, pg = null;
    if (filter) list = await api('/admin/tickets/filter?status=' + filter);
    else {
      const d = await api(`/admin/tickets?page=${page}&size=${pageSize()}`);
      list = d.content; pg = d.page || d;
    }
    allRows = list;
    const rows = list.map(t => (cache[t.id] = t, `<tr><td>${t.id}</td><td>${esc(t.title)}</td><td>${badge(t.status)}</td>
      <td>${t.priority}</td><td>${esc(t.createdByEmail)}</td><td>${esc(t.assignedToEmail || 'Not assigned')}</td>
      <td><button class="ghost" onclick="assign(${t.id})">Assign</button><button class="ghost" onclick="openComments(${t.id})">Comments</button></td></tr>`)).join('');
    return `<div class="bar"><h2>All tickets</h2><button class="ghost" onclick="exportCsv()">Export CSV</button>
      <select style="width:auto" onchange="filter=this.value;page=0;render()">
        <option value="">All statuses</option>${STATUS.map(s => `<option ${s === filter ? 'selected' : ''}>${s}</option>`).join('')}
      </select></div>
      <div class="tw"><table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Priority</th><th>Raised by</th><th>Agent</th><th></th></tr></thead>
      <tbody>${rows || '<tr><td colspan="7" class="mu">No tickets found.</td></tr>'}</tbody></table></div>` +
      (pg ? `<div class="row c"><button class="ghost" ${page <= 0 ? 'disabled' : ''} onclick="page--;render()">Previous</button>
        <span class="mu">Page ${pg.number + 1} of ${Math.max(pg.totalPages, 1)}</span>
        <button class="ghost" ${page + 1 >= pg.totalPages ? 'disabled' : ''} onclick="page++;render()">Next</button></div>` : '');
  },

  async users() {
    const us = await api('/admin/users');
    return `<div class="bar"><h2>Manage roles</h2></div>
      <form class="card form" onsubmit="setRole(event)">
        <label>User<select name="id" required>${us.map(u =>
          `<option value="${u.id}">${esc(u.fullName)} (${esc(u.email)}) - ${u.role}</option>`).join('')}</select></label>
        <label>New role<select name="role">${opts(['EMPLOYEE', 'AGENT', 'ADMIN'])}</select></label>
        <button class="btn" style="justify-self:start">Update role</button>
      </form>
      <p class="mu">Role changes apply on the user's next request. You cannot change your own role.</p>
      <div class="card"><h4>All users</h4>${us.map(u => `<div class="rl static">
        <span><b>${esc(u.fullName)}</b><div class="mu">${esc(u.email)}</div></span>
        <span class="meta"><span class="b p-LOW">${u.role}</span>
          ${u.role === 'AGENT' ? `<span class="b ${u.available ? 's-RESOLVED' : 's-CLOSED'}">${u.available ? 'Available' : 'Away'}</span>` : ''}
          <span class="b ${u.enabled ? 's-RESOLVED' : 's-CLOSED'}">${u.enabled ? 'Active' : 'Disabled'}</span>
          ${u.email === me.email ? '' : `<button class="ghost" onclick="toggleUser(${u.id}, ${!u.enabled})">${u.enabled ? 'Disable' : 'Enable'}</button>`}</span></div>`).join('')}</div>`;
  }
};

async function render() {
  const nav = $('#nav'), app = $('#app');
  if (me && me.exp * 1000 < Date.now()) { token = null; me = null; localStorage.removeItem('rt'); }
  if (!me) { nav.innerHTML = '<button class="ghost" id="theme" onclick="toggleTheme()">Dark mode</button>'; applyTheme(); app.innerHTML = authView(); return; }

  const tabs = [['home', 'Dashboard'], ['mine', 'My tickets'], ['kb', 'Help center']];
  if (me.role !== 'EMPLOYEE') tabs.push(['assigned', 'Assigned to me']);
  if (me.role === 'ADMIN') tabs.push(['all', 'All tickets'], ['users', 'Roles'], ['ai', 'AI insights']);
  if (!tabs.some(t => t[0] === tab)) tab = 'home';
  if (tab !== lastTab) { q = fs = fp = ''; kq = kc = ''; lastTab = tab; }

  nav.innerHTML = `<div class="pm">
    <button class="pbtn" id="pbtn" onclick="toggleMenu(event)" aria-haspopup="true" aria-expanded="false" aria-label="Open profile menu">
      <span class="av">${esc(initials())}</span><span class="pname">${esc(me.email)}</span><span aria-hidden="true">&#9662;</span>
    </button>
    <div class="pmenu" id="pmenu" hidden>
      <div class="pinfo"><b>${esc(me.email)}</b><span class="b p-LOW">${esc(me.role)}</span></div>
      <button onclick="openProfile()">My profile</button>
      <button onclick="openSettings()">Settings</button>
      <button id="theme" onclick="toggleTheme()">Dark mode</button>
      <button class="danger" onclick="logout()">Sign out</button>
    </div></div>`;
  applyTheme();
  app.innerHTML = `<div class="tabs">${tabs.map(([k, l]) =>
    `<button class="${k === tab ? 'on' : ''}" onclick="tab='${k}';page=0;render()">${l}</button>`).join('')}</div>
    <div id="view" class="mu">Loading…</div>`;
  try { $('#view').className = ''; $('#view').innerHTML = await views[tab](); }
  catch (e) { $('#view').innerHTML = `<div class="card"><b>This page could not load.</b><p class="mu">${esc(e.message)}</p></div>`; toast(e.message, 1); }
}

/* ---------- actions ---------- */
const newTicket = () => modal('New ticket', `
  <label>Screenshot of the error (optional)<input type="file" accept="image/png,image/jpeg,image/webp" onchange="fromShot(this)"></label><div id="shotmsg" class="mu"></div>
  <label>Title<input name="title" required minlength="5" maxlength="100" oninput="suggest(this.value)" autocomplete="off"></label><div id="sug"></div>
  <label>Description<textarea name="description" rows="4" required minlength="10" maxlength="2000"></textarea></label>
  <label>Priority<select name="priority">${opts(PRI, localStorage.getItem('rpri') || 'MEDIUM')}</select></label>`,
  async b => { const r = await api('/employee/tickets', 'POST', b); toast(r.warning || 'Ticket created', !!r.warning); render(); });

const editTicket = id => {
  const t = cache[id];
  modal('Edit ticket #' + id, `
    <label>Title<input name="title" value="${esc(t.title)}" required minlength="5" maxlength="100"></label>
    <label>Description<textarea name="description" rows="4" required minlength="10" maxlength="2000">${esc(t.description)}</textarea></label>`,
    async b => { const r = await api('/employee/tickets/' + id, 'PUT', b); toast(r.warning || 'Ticket updated', !!r.warning); render(); });
};

async function setStatus(id) {
  try {
    await api(`/agent/tickets/${id}/status`, 'PATCH', { status: $('#st' + id).value });
    toast('Status updated'); render();
  } catch (e) { toast(e.message, 1); }
}

async function assign(id) {
  let agents;
  try { agents = (await api('/admin/users?role=AGENT')).filter(a => a.enabled); } catch (e) { return toast(e.message, 1); }
  if (!agents.length) return toast('No agents yet. Promote a user to AGENT in the Roles tab.', 1);
  const now = cache[id] && cache[id].assignedToEmail;
  modal('Assign ticket #' + id,
    `<label>Agent<select name="agentId" id="agsel" required>${agents.map(a =>
      `<option value="${a.id}" ${a.email === now ? 'selected' : ''}>${esc(a.fullName)} (${esc(a.email)})${a.available ? '' : ' - away'}</option>`).join('')}</select></label>
     <button type="button" class="ghost" onclick="suggestAgent(${id})">Suggest with AI</button><div id="agmsg" class="mu"></div>`,
    async b => { await api(`/admin/tickets/${id}/assign`, 'PATCH', { agentId: +b.agentId }); toast('Ticket assigned'); render(); });
}

async function setRole(e) {
  e.preventDefault();
  const b = Object.fromEntries(new FormData(e.target));
  try {
    await api(`/admin/users/${b.id}/role`, 'PATCH', { role: b.role });
    toast('Role updated'); render();
  } catch (x) { toast(x.message, 1); }
}

/* ---------- comments ---------- */
async function openComments(id) {
  dlg.innerHTML = `<h3>Ticket #${id} comments</h3>
    <div class="row" style="margin:0 0 10px"><button type="button" class="ghost" onclick="catchUp(${id})">Catch me up</button>${me.role !== 'EMPLOYEE' ? `<button type="button" class="ghost" onclick="draftReply(${id})">Draft reply</button>` : ''}${tplSelect()}</div><div id="ai-out"></div>
    <div id="thread" class="thread mu">Loading…</div>
    <form id="cf" class="form"><textarea name="message" rows="3" maxlength="1000" required placeholder="Write a comment"></textarea>
    <div class="row"><button type="button" class="ghost" onclick="dlg.close()">Close</button><button class="btn">Send</button></div></form>`;
  dlg.showModal();
  const load = async () => {
    const box = $('#thread');
    try {
      const l = await api(`/tickets/${id}/comments`);
      box.className = 'thread';
      box.innerHTML = l.length ? l.map(c => `<div class="msg ${c.authorEmail === me.email ? 'self' : ''}">
        <div class="meta"><b>${esc(c.authorName)}</b><span class="b p-LOW">${c.authorRole}</span><span>${new Date(c.createdAt).toLocaleString()}</span></div>
        <div>${esc(c.message)}</div></div>`).join('') : '<p class="mu">No comments yet. Start the conversation.</p>';
      box.scrollTop = box.scrollHeight;
    } catch (e) { box.textContent = e.message; }
  };
  $('#cf').onsubmit = async e => {
    e.preventDefault();
    const message = new FormData(e.target).get('message').trim();
    if (!message) return;
    try { const c = await api(`/tickets/${id}/comments`, 'POST', { message }); if (c.warning) toast(c.warning, 1); e.target.reset(); await load(); }
    catch (x) { toast(x.message, 1); }
  };
  load();
}

/* ---------- knowledge base ---------- */
function readArticle(id) {
  const a = arts.find(x => x.id === id);
  dlg.innerHTML = `<h3>${esc(a.title)}</h3>
    <div class="meta"><span class="b p-LOW">${esc(a.category)}</span><span>By ${esc(a.authorName)}</span><span>Updated ${new Date(a.updatedAt).toLocaleDateString()}</span></div>
    <div class="article">${esc(a.content)}</div>
    <div class="row"><button class="ghost" onclick="dlg.close()">Close</button></div>`;
  dlg.showModal();
}

const articleForm = a => `
  <label>Title<input name="title" required minlength="5" maxlength="150" value="${esc(a?.title)}"></label>
  <label>Category<input name="category" required maxlength="50" list="cats" value="${esc(a?.category)}">
    <datalist id="cats">${[...new Set(arts.map(x => x.category))].map(c => `<option value="${esc(c)}">`).join('')}</datalist></label>
  <label>Content<textarea name="content" rows="8" required maxlength="10000">${esc(a?.content)}</textarea></label>`;

const newArticle = () => modal('New article', articleForm(),
  async b => { await api('/agent/knowledge', 'POST', b); toast('Article published'); render(); });

const editArticle = id => modal('Edit article', articleForm(arts.find(a => a.id === id)),
  async b => { await api('/agent/knowledge/' + id, 'PUT', b); toast('Article updated'); render(); });

async function deleteArticle(id) {
  if (!confirm('Delete this article?')) return;
  try { await api('/admin/knowledge/' + id, 'DELETE'); toast('Article deleted'); render(); }
  catch (e) { toast(e.message, 1); }
}

// shows matching articles while an employee types a new ticket's title
function suggest(v) {
  clearTimeout(sugT);
  const box = $('#sug');
  if (v.trim().length < 4) { box.innerHTML = ''; return; }
  sugT = setTimeout(async () => {
    try {
      const l = (await api('/knowledge?q=' + encodeURIComponent(v.trim()))).slice(0, 3);
      box.innerHTML = l.length ? `<div class="sug"><b>These articles might already help:</b>${l.map(a =>
        `<details><summary>${esc(a.title)}</summary><div class="article">${esc(a.content)}</div></details>`).join('')}</div>` : '';
    } catch { box.innerHTML = ''; }
  }, 350);
}

/* ---------- AI features ---------- */
async function fromShot(inp) {
  const f = inp.files[0], msg = $('#shotmsg');
  if (!f) return;
  if (f.size > 3 * 1024 * 1024) { msg.textContent = 'Image must be under 3 MB.'; return; }
  msg.textContent = 'Reading the screenshot…';
  try {
    const data = await new Promise((ok, no) => {
      const r = new FileReader();
      r.onload = () => ok(r.result.split(',')[1]);
      r.onerror = no;
      r.readAsDataURL(f);
    });
    const d = await api('/employee/ai/screenshot', 'POST', { mediaType: f.type, data });
    const el = inp.closest('form').elements;
    el.title.value = d.title; el.description.value = d.description; el.priority.value = d.priority;
    msg.textContent = 'Filled from your screenshot. Please check it before saving.';
  } catch (e) { msg.textContent = e.message; }
}

async function catchUp(id) {
  const o = $('#ai-out');
  o.innerHTML = '<p class="mu">Summarising…</p>';
  try {
    const r = await api(`/tickets/${id}/ai/summary`, 'POST');
    o.innerHTML = `<div class="sug" style="margin-bottom:10px;white-space:pre-wrap">${esc(r.summary)}</div>`;
  } catch (e) { o.textContent = e.message; }
}

async function draftReply(id) {
  const o = $('#ai-out');
  o.innerHTML = '<p class="mu">Drafting from the knowledge base…</p>';
  try {
    const r = await api(`/agent/ai/tickets/${id}/reply-draft`, 'POST');
    if (!r.reply) { o.innerHTML = `<div class="sug" style="margin-bottom:10px">${esc(r.message)}</div>`; return; }
    document.querySelector('#cf textarea').value = r.reply;
    o.innerHTML = `<div class="sug" style="margin-bottom:10px">Draft added below. Based on: ${r.articles.map(a => esc(a.title)).join(', ')}. Review it before sending.</div>`;
  } catch (e) { o.textContent = e.message; }
}

async function draftArticle(id) {
  toast('Drafting article…');
  try {
    const d = await api(`/agent/ai/tickets/${id}/article-draft`, 'POST');
    modal('AI draft: review before publishing',
      articleForm(d) + (d.similar.length ? `<p class="mu">Similar articles already exist: ${d.similar.map(s => esc(s.title)).join(', ')}. Consider editing one instead.</p>` : ''),
      async b => { await api('/agent/knowledge', 'POST', b); toast('Article published'); });
  } catch (e) { toast(e.message, 1); }
}

async function suggestAgent(id) {
  const m = $('#agmsg');
  m.textContent = 'Checking workloads…';
  try {
    const s = await api(`/admin/ai/tickets/${id}/suggest-agent`, 'POST');
    $('#agsel').value = s.agentId;
    m.textContent = `Suggested: ${s.agentName}. ${s.reason}`;
  } catch (e) { m.textContent = e.message; }
}

async function scanOutages() {
  const box = $('#out');
  box.textContent = 'Scanning…';
  try {
    outages = await api('/admin/ai/outages', 'POST');
    box.innerHTML = outages.length ? outages.map((g, i) => `<div class="sug" style="margin-top:10px">
      <b>Possible outage: ${esc(g.label)} (${g.ticketIds.length} tickets)</b>
      <ul>${g.titles.map(t => `<li>${esc(t)}</li>`).join('')}</ul>
      <button class="btn" onclick="linkIncident(${i})">Link as one incident</button></div>`).join('')
      : '<p class="mu">No groups of similar tickets found.</p>';
  } catch (e) { box.textContent = e.message; }
}

const linkIncident = i => modal('Link as one incident',
  `<label>Incident name<input name="title" required maxlength="120" value="${esc(outages[i].label)}"></label>`,
  async b => {
    const r = await api('/admin/incidents', 'POST', { title: b.title, ticketIds: outages[i].ticketIds });
    toast(`${r.ticketCount} tickets linked to "${r.title}"`);
    scanOutages();
  });

async function askData(e) {
  e.preventDefault();
  const box = $('#ans');
  box.textContent = 'Thinking…';
  try {
    const r = await api('/admin/ai/ask', 'POST', { question: new FormData(e.target).get('q') });
    box.innerHTML = `<p><b>${esc(r.answer)}</b></p>` + r.tickets.map(t =>
      `<div class="rl"><span>#${t.id} ${esc(t.title)}</span><span class="meta">${badge(t.status)}<span class="b p-${t.priority}">${t.priority}</span></span></div>`).join('');
  } catch (x) { box.textContent = x.message; }
}

async function handover() {
  const box = $('#ho');
  box.textContent = 'Writing…';
  try {
    const r = await api('/admin/ai/handover', 'POST');
    box.innerHTML = `<div class="article">${esc(r.note)}</div>`;
  } catch (e) { box.textContent = e.message; }
}

/* ---------- profile menu ---------- */
const initials = () => me.email.slice(0, 2).toUpperCase();
const pageSize = () => +localStorage.getItem('rpage') || 10;

function toggleMenu(e) {
  e.stopPropagation();
  const m = $('#pmenu');
  m.hidden = !m.hidden;
  $('#pbtn').setAttribute('aria-expanded', String(!m.hidden));
}
function closeMenu() {
  const m = document.getElementById('pmenu');
  if (m) { m.hidden = true; document.getElementById('pbtn').setAttribute('aria-expanded', 'false'); }
}
document.addEventListener('click', e => { if (!e.target.closest('.pm')) closeMenu(); });
document.addEventListener('keydown', e => { if (e.key === 'Escape') closeMenu(); });

async function openProfile() {
  closeMenu();
  let m = {};
  try { m = await api('/account/me'); } catch {}
  const about = {
    ADMIN: 'You can manage all tickets, assign agents, change roles, and use AI insights.',
    AGENT: 'You work the tickets assigned to you and publish Help center articles.',
    EMPLOYEE: 'You raise tickets and follow their progress.'
  }[me.role];
  dlg.innerHTML = `<h3>My profile</h3>
    <div class="prof"><span class="av big">${esc(initials())}</span>
      <div><b>${esc(m.fullName || me.email)}</b><div class="mu">${esc(me.email)}${m.phone ? ' &middot; ' + esc(m.phone) : ''}</div><div class="mu">Role: ${esc(me.role)}</div></div></div>
    <p class="mu">${about}</p>
    <div class="row"><button class="ghost" onclick="dlg.close()">Close</button></div>`;
  dlg.showModal();
}

const overdueDays = () => +localStorage.getItem('rover') || 3;
const tplKey = () => 'rtpl:' + me.email;
const templates = () => { try { return JSON.parse(localStorage.getItem(tplKey()) || '[]'); } catch { return []; } };

const tplSelect = () => {
  if (me.role === 'EMPLOYEE') return '';
  const t = templates();
  return t.length ? `<select style="width:auto" onchange="useTemplate(this)" aria-label="Insert a reply template"><option value="">Insert template…</option>${t.map(x => `<option value="${esc(x.id)}">${esc(x.title)}</option>`).join('')}</select>` : '';
};
function useTemplate(sel) {
  const t = templates().find(x => x.id === sel.value);
  const box = document.querySelector('#cf textarea');
  if (t && box) { box.value = (box.value ? box.value + '\n' : '') + t.text; box.focus(); }
  sel.value = '';
}
function paintTpl() {
  const box = document.getElementById('tpl-list');
  if (!box) return;
  const l = templates();
  box.innerHTML = l.length ? l.map(t => `<div class="rl static"><span><b>${esc(t.title)}</b><div class="mu">${esc(t.text.slice(0, 80))}${t.text.length > 80 ? '…' : ''}</div></span>
    <button class="ghost" onclick="delTemplate('${esc(t.id)}')">Delete</button></div>`).join('') : '<p class="mu">No templates yet.</p>';
}
function delTemplate(id) {
  localStorage.setItem(tplKey(), JSON.stringify(templates().filter(t => t.id !== id)));
  paintTpl();
}

async function toggleUser(id, enabled) {
  if (!enabled && !confirm('Disable this user? They will be signed out and cannot sign in until you enable them again.')) return;
  try {
    await api(`/admin/users/${id}/enabled`, 'PATCH', { enabled });
    toast(enabled ? 'User enabled' : 'User disabled');
    render();
  } catch (e) { toast(e.message, 1); }
}

function showPane(id) {
  document.querySelectorAll('.set .pane').forEach(p => { p.hidden = p.id !== 'p-' + id; });
  document.getElementById('set-menu').hidden = !!id;
  document.getElementById('set-head').hidden = !!id;
}

async function openSettings() {
  closeMenu();
  let m;
  try { m = await api('/account/me'); } catch (e) { return toast(e.message, 1); }
  const staff = me.role !== 'EMPLOYEE', agent = me.role === 'AGENT';
  const start = localStorage.getItem('rstart') || 'home';
  const starts = [['home', 'Dashboard'], ['mine', 'My tickets'], ['kb', 'Help center']]
    .concat(staff ? [['assigned', 'Assigned to me']] : [], me.role === 'ADMIN' ? [['all', 'All tickets']] : []);

  dlg.innerHTML = `<h3 id="set-head">Settings</h3><div class="set"><div id="set-menu"><button type="button" class="mi" onclick="showPane('prof')">Profile<span>&rsaquo;</span></button><button type="button" class="mi" onclick="showPane('pw')">Change password<span>&rsaquo;</span></button><button type="button" class="mi" onclick="showPane('pref')">Preferences<span>&rsaquo;</span></button>${agent ? `<button type="button" class="mi" onclick="showPane('avail')">Availability<span>&rsaquo;</span></button>` : ''}${staff ? `<button type="button" class="mi" onclick="showPane('tpl')">Reply templates<span>&rsaquo;</span></button>` : ''}</div>
    <section class="pane" id="p-prof" hidden><button type="button" class="back" onclick="showPane('')">&larr; Back</button><h4>Profile</h4>
      <form class="form" id="f-prof">
        <label>Full name<input name="fullName" required minlength="3" maxlength="50" value="${esc(m.fullName)}"></label>
        <label>Phone<input name="phone" required pattern="[0-9]{10}" placeholder="10 digits" value="${esc(m.phone)}"></label>
        <button class="btn" style="justify-self:start">Save profile</button></form></section>
    <section class="pane" id="p-pw" hidden><button type="button" class="back" onclick="showPane('')">&larr; Back</button><h4>Change password</h4>
      <form class="form" id="f-pw" autocomplete="off">
        <label>Current password<input name="currentPassword" type="password" required></label>
        <label>New password (8 to 20 characters)<input name="newPassword" type="password" required minlength="8" maxlength="20"></label>
        <label>Confirm new password<input name="confirm" type="password" required></label>
        <button class="btn" style="justify-self:start">Update password</button></form></section>
    <section class="pane" id="p-pref" hidden><button type="button" class="back" onclick="showPane('')">&larr; Back</button><h4>Preferences</h4>
      <form class="form" id="f-pref">
        <label>Start page after sign-in<select name="start">${starts.map(([k, l]) => `<option value="${k}" ${k === start ? 'selected' : ''}>${l}</option>`).join('')}</select></label>
        <label>Default priority for new tickets<select name="pri">${opts(PRI, localStorage.getItem('rpri') || 'MEDIUM')}</select></label>
        <label>Mark open tickets overdue after (days)<input name="over" type="number" min="1" max="30" value="${overdueDays()}"></label>
        ${me.role === 'ADMIN' ? `<label>Tickets per page (All tickets)<select name="rows">${[10, 25, 50].map(n => `<option ${n === pageSize() ? 'selected' : ''}>${n}</option>`).join('')}</select></label>` : ''}
        <button class="btn" style="justify-self:start">Save preferences</button></form></section>
    ${agent ? `<section class="pane" id="p-avail" hidden><button type="button" class="back" onclick="showPane('')">&larr; Back</button><h4>Availability</h4>
      <label class="chk"><input type="checkbox" id="avail" ${m.available ? 'checked' : ''}> I am available for new tickets</label>
      <p class="mu">When you are away, the admin's AI suggestion will not pick you.</p></section>` : ''}
    ${staff ? `<section class="pane" id="p-tpl" hidden><button type="button" class="back" onclick="showPane('')">&larr; Back</button><h4>Reply templates</h4><div id="tpl-list"></div>
      <form class="form" id="f-tpl">
        <label>Title<input name="title" required maxlength="40"></label>
        <label>Reply text<textarea name="text" rows="3" required maxlength="1000"></textarea></label>
        <button class="btn" style="justify-self:start">Add template</button></form>
      <p class="mu">Templates are saved in this browser only.</p></section>` : ''}
    </div><div class="row"><button type="button" class="ghost" onclick="dlg.close()">Close</button></div>`;
  dlg.showModal();

  $('#f-prof').onsubmit = async e => {
    e.preventDefault();
    try { await api('/account/me', 'PUT', Object.fromEntries(new FormData(e.target))); toast('Profile saved'); }
    catch (x) { toast(x.message, 1); }
  };
  $('#f-pw').onsubmit = async e => {
    e.preventDefault();
    const b = Object.fromEntries(new FormData(e.target));
    if (b.newPassword !== b.confirm) return toast('The new passwords do not match.', 1);
    try {
      await api('/account/password', 'PATCH', { currentPassword: b.currentPassword, newPassword: b.newPassword });
      e.target.reset(); toast('Password updated');
    } catch (x) { toast(x.message, 1); }
  };
  $('#f-pref').onsubmit = e => {
    e.preventDefault();
    const b = Object.fromEntries(new FormData(e.target));
    localStorage.setItem('rstart', b.start);
    localStorage.setItem('rpri', b.pri);
    localStorage.setItem('rover', String(Math.min(30, Math.max(1, +b.over || 3))));
    if (b.rows) localStorage.setItem('rpage', b.rows);
    page = 0; toast('Preferences saved'); render();
  };
  const av = $('#avail');
  if (av) av.onchange = async () => {
    try {
      await api('/agent/availability', 'PATCH', { available: av.checked });
      toast(av.checked ? 'You are available' : 'You are marked away');
    } catch (x) { av.checked = !av.checked; toast(x.message, 1); }
  };
  const ft = $('#f-tpl');
  if (ft) {
    ft.onsubmit = e => {
      e.preventDefault();
      const b = Object.fromEntries(new FormData(e.target)), l = templates();
      if (l.length >= 20) return toast('You can keep up to 20 templates.', 1);
      l.push({ id: String(Date.now()), title: b.title.trim(), text: b.text.trim() });
      localStorage.setItem(tplKey(), JSON.stringify(l));
      e.target.reset(); paintTpl(); toast('Template added');
    };
    paintTpl();
  }
}

/* ---------- csv + theme ---------- */
function exportCsv() {
  const head = ['ID', 'Title', 'Status', 'Priority', 'Raised by', 'Agent', 'Created'];
  const rows = [head].concat(allRows.map(t => [t.id, t.title, t.status, t.priority, t.createdByEmail, t.assignedToEmail || '', t.createdAt]));
  const csv = rows.map(r => r.map(v => {
    let s = String(v ?? '');
    if (/^[=+\-@]/.test(s)) s = "'" + s;          // block spreadsheet formula injection
    return '"' + s.replace(/"/g, '""') + '"';
  }).join(',')).join('\n');
  const a = document.createElement('a');
  a.href = URL.createObjectURL(new Blob(['\ufeff' + csv], { type: 'text/csv' }));
  a.download = 'tickets.csv';
  a.click();
  URL.revokeObjectURL(a.href);
}

const isDark = () => {
  const s = localStorage.getItem('rtheme');
  return s ? s === 'dark' : matchMedia('(prefers-color-scheme: dark)').matches;
};
function applyTheme() {
  document.documentElement.dataset.theme = isDark() ? 'dark' : 'light';
  const b = $('#theme');
  if (b) b.textContent = isDark() ? 'Light mode' : 'Dark mode';
}
function toggleTheme() {
  localStorage.setItem('rtheme', isDark() ? 'light' : 'dark');
  applyTheme();
}

/* ---------- start ---------- */
applyTheme();
tab = localStorage.getItem('rstart') || 'home';
if (token) { me = parse(token); if (!me) { token = null; localStorage.removeItem('rt'); } }
render();

// show unexpected script errors on screen instead of a blank page
window.addEventListener('error', ev => {
  const a = document.getElementById('app');
  if (a) a.insertAdjacentHTML('afterbegin', `<div class="card"><b>Something went wrong in the page script.</b><p class="mu">${esc(ev.message)} (line ${ev.lineno})</p></div>`);
});