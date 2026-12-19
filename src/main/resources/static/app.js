// Nook demo client. Plain JavaScript, no build step. Talks to the REST API with HTTP Basic.
'use strict';
const $ = (s) => document.querySelector(s);
let auth = sessionStorage.getItem('nook-auth');
let me = sessionStorage.getItem('nook-user');
let isStaff = sessionStorage.getItem('nook-staff') === 'true';
let selection = null; // {room, start, end}

async function api(method, url, body) {
  const res = await fetch(url, {
    method,
    headers: { 'Authorization': 'Basic ' + auth, ...(body ? { 'Content-Type': 'application/json' } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) throw new Error((data && (data.detail || data.code)) || res.statusText);
  return data;
}

function say(text, ok = true) { const m = $('#message'); m.textContent = text; m.className = ok ? 'ok' : 'err'; }
const hhmm = (iso) => iso.substring(11, 16);
const plus30 = (iso) => { const d = new Date(iso + 'Z'); d.setUTCMinutes(d.getUTCMinutes() + 30); return d.toISOString().substring(0, 19); };

async function signIn(e) {
  e.preventDefault();
  const f = new FormData(e.target);
  auth = btoa(f.get('username') + ':' + f.get('password'));
  try {
    await api('GET', '/api/reservations/mine');
    me = f.get('username');
    // A staff member can open the desk view; a student gets 403.
    isStaff = await fetch('/api/admin/day?date=' + today(), { headers: { Authorization: 'Basic ' + auth } }).then(r => r.ok);
    sessionStorage.setItem('nook-auth', auth); sessionStorage.setItem('nook-user', me); sessionStorage.setItem('nook-staff', isStaff);
    start();
  } catch (err) { auth = null; alertLogin('Sign-in failed. Check the username and password.'); }
}
function alertLogin(t) { let p = $('#login .hint'); p.textContent = t; p.style.color = '#b42318'; }
function signOut() { sessionStorage.clear(); location.reload(); }
function today() { const d = new Date(); return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().substring(0, 10); }

async function loadGrid() {
  const date = $('#day').value;
  const rooms = await api('GET', '/api/availability?date=' + date);
  const head = '<tr><th class="room">Room</th>' + rooms[0].slots.map((s, i) => `<th>${i % 2 === 0 ? hhmm(s.start) : ''}</th>`).join('') + '</tr>';
  const rows = rooms.map(r => `<tr><th class="room">${r.roomCode} <small>(${r.capacity}${r.type === 'COMPUTER_LAB' ? ', lab' : ''})</small></th>` +
    r.slots.map(s => `<td class="${s.state}" title="${hhmm(s.start)}–${hhmm(s.end)} ${s.state.toLowerCase()}" data-room="${r.roomCode}" data-start="${s.start}" data-state="${s.state}"></td>`).join('') + '</tr>').join('');
  $('#grid').innerHTML = `<table class="grid">${head}${rows}</table>`;
  const select = document.querySelector('#block-form select');
  if (select && !select.options.length) select.innerHTML = rooms.map(r => `<option>${esc(r.roomCode)}</option>`).join('');
  paintSelection();
}

function onCellClick(e) {
  const td = e.target.closest('td'); if (!td || td.dataset.state !== 'FREE') return;
  const room = td.dataset.room, startIso = td.dataset.start;
  if (!selection || selection.room !== room || startIso < selection.start || selection.done) {
    selection = { room, start: startIso, end: plus30(startIso) };
  } else {
    selection.end = plus30(startIso); selection.done = true;
  }
  paintSelection();
}
function paintSelection() {
  document.querySelectorAll('td.selected').forEach(td => td.classList.remove('selected'));
  if (!selection) { $('#pending').hidden = true; return; }
  document.querySelectorAll(`td[data-room="${selection.room}"]`).forEach(td => {
    if (td.dataset.start >= selection.start && td.dataset.start < selection.end) td.classList.add('selected');
  });
  $('#pending').hidden = false;
  $('#pending-text').textContent = `${selection.room}, ${selection.start.substring(0, 10)} ${hhmm(selection.start)}–${hhmm(selection.end)}`;
}
async function confirmBooking() {
  try {
    const r = await api('POST', '/api/reservations', { roomCode: selection.room, start: selection.start, end: selection.end });
    say(r.status === 'PENDING_APPROVAL'
      ? `Requested ${selection.room} ${hhmm(selection.start)}–${hhmm(selection.end)}. Computer labs need desk approval.`
      : `Booked ${selection.room} ${hhmm(selection.start)}–${hhmm(selection.end)}.`);
  } catch (err) { say(err.message, false); }
  selection = null; refresh();
}

// Server text (owner names, block reasons) is escaped before it goes into innerHTML (NOOK-21, review finding).
const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

async function loadMine() {
  const list = await api('GET', '/api/reservations/mine');
  $('#mine tbody').innerHTML = list.map(r => row(r, false)).join('') || '<tr><td colspan="4" class="hint">No bookings yet.</td></tr>';
}
function row(r, withOwner) {
  let actions = '';
  if (r.status === 'ACTIVE') actions = `<button class="small secondary" data-act="cancel" data-id="${r.id}">Cancel</button> <button class="small secondary" data-act="end-now" data-id="${r.id}">End now</button>`;
  if (r.status === 'PENDING_APPROVAL') actions = withOwner && isStaff
    ? `<button class="small" data-act="approve" data-id="${r.id}">Approve</button> <button class="small secondary" data-act="reject" data-id="${r.id}">Reject</button>`
    : `<button class="small secondary" data-act="cancel" data-id="${r.id}">Withdraw</button>`;
  const reasonNote = r.closedReason || r.rejectionReason;
  return `<tr><td>${esc(r.roomCode)}</td><td>${r.start.substring(0, 10)} ${hhmm(r.start)}–${hhmm(r.end)}</td>` +
    (withOwner ? `<td>${esc(r.owner)}</td>` : '') + `<td>${esc(r.status.replace('_', ' ').toLowerCase())}` +
    (reasonNote ? ` <small>(${esc(reasonNote)})</small>` : '') + `</td><td>${actions}</td></tr>`;
}
async function onAction(e) {
  const b = e.target.closest('button[data-act]'); if (!b) return;
  const staffAct = b.dataset.act === 'approve' || b.dataset.act === 'reject';
  const url = staffAct ? `/api/admin/reservations/${b.dataset.id}/${b.dataset.act}` : `/api/reservations/${b.dataset.id}/${b.dataset.act}`;
  const done = { cancel: 'Booking cancelled.', 'end-now': 'Booking ended; the rest of the slot is free.', approve: 'Lab booking approved.', reject: 'Lab booking rejected.' };
  // NOOK-18, NOOK-24 & NOOK-37: in the desk list, cancelling, ending early or rejecting sends the reason typed above the list
  const needsDeskReason = (b.dataset.act === 'cancel' || b.dataset.act === 'reject' || b.dataset.act === 'end-now') && b.closest('#day-list');
  const body = needsDeskReason ? { reason: $('#desk-reason').value } : undefined;
  try { await api('POST', url, body); say(done[b.dataset.act]); }
  catch (err) { say(err.message, false); }
  refresh();
}

async function loadDesk() {
  if (!isStaff) return;
  const day = await api('GET', '/api/admin/day?date=' + $('#day').value);
  const rows = day.reservations.map(r => row(r, true));
  rows.push(...day.blocks.map(b => `<tr><td>${esc(b.roomCode)}</td><td>${hhmm(b.start)}–${hhmm(b.end)}</td><td>${esc(b.createdBy)}</td><td>blocked: ${esc(b.reason)}</td><td></td></tr>`));
  $('#day-list tbody').innerHTML = rows.join('') || '<tr><td colspan="5" class="hint">Nothing booked on this day.</td></tr>';
}
async function block(e) {
  e.preventDefault();
  const f = new FormData(e.target), d = $('#day').value;
  try {
    await api('POST', '/api/admin/blocks', { roomCode: f.get('roomCode'), start: `${d}T${f.get('from')}`, end: `${d}T${f.get('to')}`, reason: f.get('reason') });
    say('Room blocked.');
  } catch (err) { say(err.message, false); }
  refresh();
}

function refresh() { loadGrid().catch(err => say(err.message, false)); loadMine(); loadDesk(); }
function start() {
  $('#login').hidden = true; $('#app').hidden = false; $('#who').hidden = false;
  $('#who-name').textContent = me + (isStaff ? ' (staff)' : '');
  $('#staff').hidden = !isStaff;
  if (!$('#day').value) $('#day').value = today();
  refresh();
}

$('#login-form').addEventListener('submit', signIn);
$('#sign-out').addEventListener('click', signOut);
$('#day').addEventListener('change', () => { selection = null; refresh(); });
$('#grid').addEventListener('click', onCellClick);
$('#confirm').addEventListener('click', confirmBooking);
$('#clear').addEventListener('click', () => { selection = null; paintSelection(); });
$('#mine').addEventListener('click', onAction);
$('#day-list').addEventListener('click', onAction);
$('#block-form').addEventListener('submit', block);
if (auth) start();
