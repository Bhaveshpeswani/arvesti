"use strict";
const words = {
    en: { addMeter: 'Add meter', address: 'Building address', reference: 'Meter reference', type: 'Meter type', unit: 'Unit', manual: 'Manual reading', remote: 'Remote reading', mode: 'Reading method', meterAdded: 'Meter added', invalidMeter: 'Check the meter details', duplicateMeter: 'This meter reference already exists in the apartment', logout: 'Sign out', welcome: 'Meter readings made simple', intro: 'Send your monthly readings or manage readings across your buildings in one place', signin: 'Sign in', email: 'Email address', password: 'Password', badLogin: 'Email or password is incorrect', demo: 'Trial environment. Use fictional data only', dashboard: 'Meter readings', resident: 'Submit your readings', month: 'Reporting month', all: 'All buildings', total: 'Manual meters', missing: 'Missing', pending: 'To review', review: 'Needs attention', approved: 'Approved', apartment: 'Apartment', previous: 'Previous reading', current: 'Current reading', submit: 'Submit reading', save: 'Save reading', enter: 'Enter reading', source: 'Received by', correct: 'Correct reading', approve: 'Approve', history: 'History', cancel: 'Cancel', reason: 'Reason for correction', export: 'Download CSV', exportHelp: 'All manual readings must be approved before export', sent: 'Reading saved', updated: 'Reading corrected', accepted: 'Reading approved', noMeters: 'No manual meters found', valueHelp: 'Enter the total displayed on the meter, not the amount used', noHistory: 'No changes recorded', loading: 'Loading', close: 'Close', contact: 'If your meter has been replaced or the reading looks wrong, contact your property manager', low: 'This reading is below the previous reading and needs correction before approval', error: 'Something went wrong. Try again', invalid: 'Enter a non-negative number with up to three decimal places', duplicate: 'A reading has already been submitted for this meter', forbidden: 'You do not have access to this action', notfound: 'Meter or reading not found', required: 'Enter a reason for the correction', complete: 'Approve all manual readings before exporting', session: 'Your session has ended. Sign in again', web: 'Website', phone: 'Phone', paper: 'Paper', sms: 'SMS', cold: 'Cold water', hot: 'Hot water', electricity: 'Electricity', heating: 'Heating', gas: 'Gas', submitted: 'Submitted', corrected: 'Corrected', trial: 'Trial', noPrevious: 'Not available', exported: 'CSV downloaded', inbox: 'Manage submissions, check exceptions and prepare the monthly export' },
    et: { addMeter: 'Lisa arvesti', address: 'Maja aadress', reference: 'Arvesti tähis', type: 'Arvesti liik', unit: 'Ühik', manual: 'Käsitsi loetav', remote: 'Kaugloetav', mode: 'Lugemisviis', meterAdded: 'Arvesti lisatud', invalidMeter: 'Kontrolli arvesti andmeid', duplicateMeter: 'Selle tähisega arvesti on korteris juba olemas', logout: 'Logi välja', welcome: 'Näitude esitamine on lihtne', intro: 'Esita kuu näidud või halda oma majade näite ühes kohas', signin: 'Logi sisse', email: 'E-posti aadress', password: 'Parool', badLogin: 'E-posti aadress või parool on vale', demo: 'Proovikeskkond. Kasuta ainult näidisandmeid', dashboard: 'Arvestite näidud', resident: 'Esita näidud', month: 'Arvestuskuu', all: 'Kõik majad', total: 'Käsitsi loetavad arvestid', missing: 'Esitamata', pending: 'Kontrollida', review: 'Vajab kontrolli', approved: 'Kinnitatud', apartment: 'Korter', previous: 'Eelmine näit', current: 'Praegune näit', submit: 'Esita näit', save: 'Salvesta näit', enter: 'Sisesta näit', source: 'Saabumise viis', correct: 'Paranda näitu', approve: 'Kinnita', history: 'Ajalugu', cancel: 'Tühista', reason: 'Paranduse põhjus', export: 'Laadi alla CSV', exportHelp: 'Enne eksporti tuleb kinnitada kõik käsitsi esitatavad näidud', sent: 'Näit salvestatud', updated: 'Näit parandatud', accepted: 'Näit kinnitatud', noMeters: 'Käsitsi loetavaid arvesteid ei leitud', valueHelp: 'Sisesta arvestil kuvatav näit, mitte tarbitud kogus', noHistory: 'Muudatusi ei ole', loading: 'Laadimine', close: 'Sulge', contact: 'Kui arvesti on vahetatud või näit tundub vale, võta ühendust halduriga', low: 'Näit on eelmisest väiksem ja vajab enne kinnitamist parandamist', error: 'Midagi läks valesti. Proovi uuesti', invalid: 'Sisesta mittenegatiivne arv kuni kolme komakohaga', duplicate: 'Selle arvesti näit on juba esitatud', forbidden: 'Sul puudub selle toimingu õigus', notfound: 'Arvestit või näitu ei leitud', required: 'Sisesta paranduse põhjus', complete: 'Kinnita enne eksporti kõik käsitsi esitatavad näidud', session: 'Seanss on lõppenud. Logi uuesti sisse', web: 'Veeb', phone: 'Telefon', paper: 'Paber', sms: 'SMS', cold: 'Külm vesi', hot: 'Soe vesi', electricity: 'Elekter', heating: 'Küte', gas: 'Gaas', submitted: 'Esitatud', corrected: 'Parandatud', trial: 'Prooviversioon', noPrevious: 'Puudub', exported: 'CSV alla laaditud', inbox: 'Halda esitatud näite, kontrolli erandeid ja koosta kuu ekspordifail' }
};
let lang = localStorage.getItem('arvesti-lang') === 'et' ? 'et' : 'en';
let me = null, meters = [], csrf = '', filter = '', selectedMonth = '', statusFilter = '';
let toastTimer;
const extra = { en: { monthPick: 'Choose month', past: 'Previous months are for viewing only', edit: 'Edit reading', remove: 'Remove reading', removeHelp: 'The reading will become missing. Its history will be kept', removed: 'Reading removed', locked: 'Already approved. Ask your property manager to make changes', periodLocked: 'Choose the current month to make changes', invalidPeriod: 'Choose a month from the last 12 months', allStatus: 'All readings', progress: 'Readings submitted', smsTitle: 'SMS inbox', smsHelp: 'Record a text message you received. Check the apartment and meter before saving', smsResident: 'Prefer SMS or phone? Ask your property manager for their submission number', smsSender: 'Sender or phone', smsText: 'Message', smsAdd: 'Add received SMS', smsSaved: 'Message saved', smsRecord: 'Record reading', smsDismiss: 'Dismiss message', smsEmpty: 'No messages waiting', smsInvalid: 'Check sender and message', smsMissing: 'Message no longer available', selectMeter: 'Choose meter', choose: 'Choose', showPassword: 'Show password', hidePassword: 'Hide password' }, et: { monthPick: 'Vali kuu', past: 'Varasemate kuude näite saab ainult vaadata', edit: 'Muuda näitu', remove: 'Eemalda näit', removeHelp: 'Näit muutub esitamata näiduks. Muudatuste ajalugu säilib', removed: 'Näit eemaldatud', locked: 'Näit on kinnitatud. Muutmiseks võta ühendust halduriga', periodLocked: 'Muutmiseks vali käesolev kuu', invalidPeriod: 'Vali kuu viimase 12 kuu seast', allStatus: 'Kõik näidud', progress: 'Esitatud näidud', smsTitle: 'SMS sõnumid', smsHelp: 'Lisa saabunud SMS. Enne salvestamist kontrolli korterit ja arvestit', smsResident: 'Soovid esitada näidu SMSi või telefoni teel? Küsi haldurilt numbrit', smsSender: 'Saatja või telefon', smsText: 'Sõnum', smsAdd: 'Lisa saabunud SMS', smsSaved: 'Sõnum salvestatud', smsRecord: 'Salvesta näit', smsDismiss: 'Eemalda sõnum', smsEmpty: 'Ootel sõnumeid ei ole', smsInvalid: 'Kontrolli saatjat ja sõnumit', smsMissing: 'Sõnum ei ole enam saadaval', selectMeter: 'Vali arvesti', choose: 'Vali', showPassword: 'Näita parooli', hidePassword: 'Peida parool' } };
const x = () => extra[lang];
const currentMonth = () => me?.period.slice(0, 7) || '';
const active = () => selectedMonth === currentMonth();
const withMonth = (path) => path + '?month=' + encodeURIComponent(selectedMonth);
const app = document.getElementById('app'), notice = document.getElementById('notice');
const t = () => words[lang];
const el = (tag, cls = '', text = '') => { const x = document.createElement(tag); x.className = cls; x.textContent = text; return x; };
function btn(text, cls, fn) { const b = el('button', cls, text); b.type = 'button'; b.onclick = () => { void fn(); }; return b; }
function field(label, type = 'text') { const wrapper = el('div', 'field'), l = el('label', '', label), i = el('input'); i.type = type; i.id = 'field-' + crypto.randomUUID(); l.htmlFor = i.id; wrapper.append(l, i); return { wrapper, i }; }
function clearNotice() { window.clearTimeout(toastTimer); notice.replaceChildren(); }
function notify(message, error = false) { clearNotice(); notice.append(el('span', '', message), btn(t().close, 'toast-close', clearNotice)); notice.dataset.error = String(error); toastTimer = window.setTimeout(clearNotice, error ? 7000 : 3500); }
async function token() {
    const r = await fetch('/api/csrf', { cache: 'no-store' });
    if (!r.ok)
        throw new Error('ERROR');
    csrf = (await r.json()).token;
}
async function api(path, method = 'GET', data) {
    const r = await fetch(path, { method, credentials: 'same-origin', cache: 'no-store', headers: method === 'GET' ? {} : { 'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrf }, body: data === undefined ? undefined : JSON.stringify(data) });
    if (r.status === 401) {
        me = null;
        selectedMonth = '';
        meters = [];
        filter = '';
        statusFilter = '';
        document.querySelectorAll('dialog').forEach(d => d.close());
        await token();
        render();
        throw new Error('SESSION');
    }
    if (!r.ok) {
        let code = 'ERROR';
        try {
            code = (await r.json()).code || code;
        }
        catch { }
        throw new Error(r.status === 403 ? 'FORBIDDEN' : code);
    }
    return r;
}
const messages = { INVALID_METER: 'invalidMeter', DUPLICATE_METER: 'duplicateMeter', INVALID_VALUE: 'invalid', ALREADY_SUBMITTED: 'duplicate', FORBIDDEN: 'forbidden', METER_NOT_FOUND: 'notfound', READING_NOT_FOUND: 'notfound', REASON_REQUIRED: 'required', LOW_READING: 'low', NOT_COMPLETE: 'complete', SESSION: 'session' };
function errorText(e) { const code = e instanceof Error ? e.message : ''; const special = { APPROVED_LOCKED: 'locked', PERIOD_LOCKED: 'periodLocked', INVALID_PERIOD: 'invalidPeriod', INVALID_SMS: 'smsInvalid', SMS_NOT_FOUND: 'smsMissing' }; return special[code] ? x()[special[code]] : t()[messages[code] || 'error']; }
function error(e) { notify(errorText(e), true); }
const kinds = { COLD_WATER: 'cold', HOT_WATER: 'hot', ELECTRICITY: 'electricity', HEATING: 'heating', GAS: 'gas' };
const statuses = { MISSING: 'missing', PENDING: 'pending', REVIEW: 'review', APPROVED: 'approved' };
const sources = { WEB: 'web', PHONE: 'phone', PAPER: 'paper', SMS: 'sms' };
function fmt(v, unit = '') { return v === null ? t().noPrevious : new Intl.NumberFormat(lang === 'et' ? 'et-EE' : 'en-GB', { maximumFractionDigits: 3 }).format(v) + (unit ? ' ' + unit : ''); }
function month() {
    if (!me)
        return '';
    return new Intl.DateTimeFormat(lang === 'et' ? 'et-EE' : 'en-GB', { month: 'long', year: 'numeric', timeZone: 'UTC' }).format(new Date((selectedMonth || currentMonth()) + '-01T00:00:00Z'));
}
function refreshChrome() {
    document.documentElement.lang = lang;
    for (const l of ['en', 'et'])
        document.getElementById(l).setAttribute('aria-pressed', String(lang === l));
    const out = document.getElementById('logout');
    out.hidden = !me;
    out.textContent = t().logout;
    document.getElementById('footer').textContent = t().demo;
}
function render() {
    refreshChrome();
    app.replaceChildren();
    app.setAttribute('aria-busy', 'false');
    if (!me)
        login();
    else if (me.role === 'MANAGER')
        manager();
    else
        resident();
}
function login() {
    const grid = el('div', 'login-grid'), intro = el('section', 'intro'), form = el('form', 'card stack');
    intro.append(el('p', 'eyebrow', t().trial), el('h1', '', t().welcome), el('p', 'lead', t().intro));
    const email = field(t().email, 'email'), pw = field(t().password, 'password');
    email.i.name = 'username';
    email.i.autocomplete = 'username';
    email.i.required = true;
    pw.i.name = 'password';
    pw.i.autocomplete = 'current-password';
    pw.i.required = true;
    const b = el('button', 'primary wide', t().signin);
    b.type = 'submit';
    const err = el('p', 'error');
    err.setAttribute('role', 'alert');
    const show = btn(x().showPassword, 'plain reveal', () => { pw.i.type = pw.i.type === 'password' ? 'text' : 'password'; show.textContent = pw.i.type === 'password' ? x().showPassword : x().hidePassword; });
    form.append(el('h2', '', t().signin), email.wrapper, pw.wrapper, show, b, err);
    form.onsubmit = async (e) => {
        e.preventDefault();
        b.disabled = true;
        err.textContent = '';
        try {
            await token();
            const r = await fetch('/login', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: new URLSearchParams({ username: email.i.value.trim(), password: pw.i.value, _csrf: csrf }) });
            if (!r.ok) {
                err.textContent = t().badLogin;
                return;
            }
            await token();
            me = await (await api('/api/me')).json();
            selectedMonth = currentMonth();
            await load();
        }
        catch (ex) {
            error(ex);
        }
        finally {
            b.disabled = false;
        }
    };
    grid.append(intro, form);
    app.append(grid);
}
function badge(m) { const label = me?.role === 'RESIDENT' && m.status === 'PENDING' ? t().submitted : t()[statuses[m.status]]; return el('span', 'status ' + m.status, label); }
function metric(label, value) { const box = el('div'); box.append(el('span', 'label', label), el('span', 'number', value)); return box; }
function heading(title, desc) { const box = el('div', 'heading'), left = el('div'); left.append(el('p', 'eyebrow', month()), el('h1', '', title), el('p', 'lead', desc)); box.append(left); return box; }
async function load() { if (!selectedMonth)
    selectedMonth = currentMonth(); meters = await (await api(withMonth('/api/meters'))).json(); clearNotice(); render(); }
function monthPicker() { const w = el('div', 'month-picker field'); const l = el('label', '', x().monthPick); const sel = el('select'); sel.id = 'reporting-month'; l.htmlFor = sel.id; const [year, monthNo] = currentMonth().split('-').map(Number); for (let i = 0; i < 12; i++) {
    const d = new Date(Date.UTC(year, monthNo - 1 - i, 1));
    const key = d.toISOString().slice(0, 7);
    const opt = el('option', '', new Intl.DateTimeFormat(lang === 'et' ? 'et-EE' : 'en-GB', { month: 'long', year: 'numeric', timeZone: 'UTC' }).format(d));
    opt.value = key;
    sel.append(opt);
} sel.value = selectedMonth; sel.onchange = async () => { const old = selectedMonth; sel.disabled = true; selectedMonth = sel.value; try {
    await load();
}
catch (e) {
    selectedMonth = old;
    sel.value = old;
    error(e);
}
finally {
    sel.disabled = false;
} }; w.append(l, sel); if (!active())
    w.append(el('p', 'subtle', x().past)); return w; }
function manager() {
    const head = heading(t().dashboard, t().inbox);
    const exp = btn(t().export, 'primary', async () => {
        try {
            const r = await api(withMonth('/api/export'));
            const url = URL.createObjectURL(await r.blob());
            const a = el('a');
            a.href = url;
            a.download = 'readings-' + selectedMonth + '.csv';
            a.click();
            setTimeout(() => URL.revokeObjectURL(url), 1000);
            notify(t().exported);
        }
        catch (e) {
            error(e);
        }
    });
    exp.disabled = meters.length === 0 || meters.some(m => m.status !== 'APPROVED');
    exp.title = t().exportHelp;
    const headActions = el('div', 'actions');
    if (active())
        headActions.append(btn(t().addMeter, 'secondary', addMeter), btn(x().smsTitle, 'secondary', smsInbox));
    headActions.append(exp);
    head.append(headActions);
    app.append(head, monthPicker());
    const stats = el('div', 'stats');
    for (const [label, n] of [[t().total, meters.length], [t().missing, meters.filter(m => m.status === 'MISSING').length], [t().pending, meters.filter(m => m.status === 'PENDING' || m.status === 'REVIEW').length], [t().approved, meters.filter(m => m.status === 'APPROVED').length]]) {
        const c = el('div', 'stat');
        c.append(el('span', '', String(label)), el('strong', '', String(n)));
        stats.append(c);
    }
    app.append(stats);
    const toolbar = el('div', 'toolbar'), select = el('select');
    select.setAttribute('aria-label', t().all);
    for (const address of ['', ...new Set(meters.map(m => m.address))]) {
        const o = el('option', '', address || t().all);
        o.value = address;
        select.append(o);
    }
    select.value = filter;
    select.onchange = () => { filter = select.value; render(); };
    const state = el('select');
    state.setAttribute('aria-label', x().allStatus);
    for (const [key, label] of [['', x().allStatus], ...Object.entries(statuses).map(([k, v]) => [k, t()[v]])]) {
        const o = el('option', '', label);
        o.value = key;
        state.append(o);
    }
    state.value = statusFilter;
    state.onchange = () => { statusFilter = state.value; render(); };
    toolbar.append(select, state);
    if (exp.disabled)
        toolbar.append(el('p', 'subtle', t().exportHelp));
    app.append(toolbar);
    const list = el('div', 'meter-list');
    for (const m of meters.filter(m => (!filter || m.address === filter) && (!statusFilter || m.status === statusFilter))) {
        const card = el('section', 'card meter'), id = el('div', 'identity');
        id.append(el('h3', '', t()[kinds[m.kind]]), el('p', 'subtle', m.address + ', ' + t().apartment + ' ' + m.apartment), el('p', 'subtle', m.reference));
        card.append(id, metric(t().previous, fmt(m.previous, m.unit)), metric(t().current, fmt(m.value, m.unit)), badge(m));
        const actions = el('div', 'actions');
        if (m.status === 'MISSING') {
            if (active())
                actions.append(btn(t().enter, 'primary', () => edit(m, false)));
            actions.append(btn(t().history, 'plain', () => showHistory(m)));
        }
        else {
            if (m.source)
                actions.append(el('span', 'subtle', t().source + ': ' + t()[sources[m.source]]));
            actions.append(btn(t().history, 'plain', () => showHistory(m)));
            if (active())
                actions.append(btn(x().edit, 'secondary', () => edit(m, true)), btn(x().remove, 'danger', () => withdraw(m)));
            if (active() && m.status === 'PENDING')
                actions.append(btn(t().approve, 'primary', async () => {
                    try {
                        await api(withMonth('/api/meters/' + m.id + '/approve'), 'POST');
                        await load();
                        notify(t().accepted);
                    }
                    catch (e) {
                        error(e);
                    }
                }));
            if (m.status === 'REVIEW')
                actions.append(el('p', 'error', t().low));
        }
        card.append(actions);
        list.append(card);
    }
    if (!list.children.length)
        list.append(el('p', 'card empty', t().noMeters));
    app.append(list);
}
function resident() {
    const root = el('div', 'resident');
    const head = heading(t().resident, t().valueHelp);
    head.querySelector('.eyebrow')?.remove();
    root.append(head);
    if (meters.length)
        root.append(el('p', 'address-line', meters[0].address + '  ' + t().apartment + ' ' + meters[0].apartment));
    root.append(monthPicker());
    const progress = el('div', 'progress-line');
    progress.append(el('strong', '', `${meters.filter(m => m.status !== 'MISSING').length} / ${meters.length}`), el('span', '', x().progress));
    root.append(progress);
    for (const m of meters) {
        const card = el('section', 'card resident-meter'), head = el('div', 'meter-head');
        head.append(el('h2', '', t()[kinds[m.kind]]), badge(m));
        card.append(head);
        card.append(el('p', 'previous-value', t().previous + ': ' + fmt(m.previous, m.unit)));
        if (m.status === 'MISSING' && active()) {
            const f = el('form', 'stack'), v = field(t().current + ' (' + m.unit + ')');
            v.i.inputMode = 'decimal';
            v.i.required = true;
            const b = el('button', 'primary wide', t().submit);
            b.type = 'submit';
            f.append(v.wrapper, b);
            const err = el('p', 'error');
            err.setAttribute('role', 'alert');
            f.append(err);
            f.onsubmit = async (e) => { e.preventDefault(); b.disabled = true; err.textContent = ''; try {
                await api(withMonth('/api/meters/' + m.id + '/reading'), 'POST', { value: parse(v.i.value), source: 'WEB' });
                await load();
                notify(t().sent);
            }
            catch (ex) {
                err.textContent = errorText(ex);
            }
            finally {
                b.disabled = false;
            } };
            card.append(f);
        }
        else if (m.status !== 'MISSING') {
            card.append(metric(t().current, fmt(m.value, m.unit)));
            if (m.status === 'REVIEW')
                card.append(el('p', 'error', lang === 'en' ? 'Check this value. It is lower than your previous reading' : 'Kontrolli näitu. See on eelmisest väiksem'));
            if (active() && m.status !== 'APPROVED') {
                const a = el('div', 'resident-actions');
                a.append(btn(x().edit, 'primary', () => edit(m, true)), btn(x().remove, 'secondary', () => withdraw(m)));
                card.append(a);
            }
            if (active() && m.status === 'APPROVED')
                card.append(el('p', 'subtle', x().locked));
        }
        root.append(card);
    }
    if (!meters.length)
        root.append(el('p', 'card empty', t().noMeters));
    root.append(el('p', 'help', x().smsResident));
    app.append(root);
}
function parse(raw) {
    const v = raw.trim().replace(',', '.');
    if (!/^\d{1,12}(\.\d{1,3})?$/.test(v))
        throw new Error('INVALID_VALUE');
    return v;
}
function modal(title) { const d = el('dialog', 'dialog'), form = el('form', 'card stack'); form.append(el('h2', '', title)); d.append(form); document.body.append(d); d.addEventListener('close', () => d.remove()); d.showModal(); return { d, form }; }
function edit(m, correct) {
    const { d, form } = modal(correct ? x().edit : t().enter);
    form.append(el('p', 'subtle', m.address + ', ' + t().apartment + ' ' + m.apartment + ', ' + t()[kinds[m.kind]]));
    const v = field(t().current + ' (' + m.unit + ')');
    v.i.required = true;
    v.i.inputMode = 'decimal';
    v.i.value = m.value === null ? '' : String(m.value);
    form.append(v.wrapper);
    const reason = field(t().reason);
    reason.i.maxLength = 300;
    reason.i.required = true;
    const source = el('select');
    source.setAttribute('aria-label', t().source);
    for (const s of ['PHONE', 'PAPER', 'SMS', 'WEB']) {
        const o = el('option', '', t()[sources[s]]);
        o.value = s;
        source.append(o);
    }
    if (correct) {
        if (me?.role === 'MANAGER')
            form.append(reason.wrapper);
    }
    else {
        const w = el('div', 'field');
        const l = el('label', '', t().source);
        source.id = 'source';
        l.htmlFor = source.id;
        w.append(l, source);
        form.append(w);
    }
    const actions = el('div', 'actions'), save = el('button', 'primary', t().save);
    save.type = 'submit';
    actions.append(btn(t().cancel, 'secondary', () => d.close()), save);
    form.append(actions);
    form.onsubmit = async (e) => {
        e.preventDefault();
        save.disabled = true;
        try {
            await api(withMonth('/api/meters/' + m.id + (correct ? '/correct' : '/reading')), 'POST', correct ? { value: parse(v.i.value), reason: reason.i.value } : { value: parse(v.i.value), source: source.value });
            d.close();
            await load();
            notify(correct ? t().updated : t().sent);
        }
        catch (ex) {
            const message = errorText(ex);
            let err = form.querySelector('.error');
            if (!err) {
                err = el('p', 'error');
                err.setAttribute('role', 'alert');
                form.append(err);
            }
            err.textContent = message;
        }
        finally {
            save.disabled = false;
        }
    };
}
async function showHistory(m) {
    try {
        const rows = await (await api('/api/meters/' + m.id + '/history')).json();
        const { d, form } = modal(t().history);
        const ul = el('ul', 'history');
        for (const r of rows) {
            const li = el('li'), label = r.action === 'WITHDRAW' ? x().removed : r.action === 'SUBMIT' || r.action === 'RESUBMIT' ? t().submitted : r.action === 'CORRECT' ? t().corrected : t().approved;
            li.append(el('strong', '', label + (r.new_value == null ? '' : '  ' + String(r.new_value) + ' ' + m.unit)), el('p', 'subtle', String(r.actor ?? '')), el('p', 'subtle', new Date(String(r.created_at)).toLocaleString(lang === 'et' ? 'et-EE' : 'en-GB')));
            if (r.reason)
                li.append(el('p', '', String(r.reason)));
            ul.append(li);
        }
        if (!rows.length)
            ul.append(el('li', '', t().noHistory));
        form.append(ul, btn(t().close, 'secondary', () => d.close()));
    }
    catch (e) {
        error(e);
    }
}
for (const l of ['en', 'et'])
    document.getElementById(l).onclick = () => { lang = l; localStorage.setItem('arvesti-lang', l); clearNotice(); render(); };
document.getElementById('logout').onclick = async () => {
    try {
        const r = await fetch('/logout', { method: 'POST', headers: { 'X-CSRF-TOKEN': csrf } });
        if (!r.ok)
            throw new Error('ERROR');
        me = null;
        meters = [];
        filter = '';
        statusFilter = '';
        selectedMonth = '';
        clearNotice();
        await token();
        render();
    }
    catch (e) {
        error(e);
    }
};
(async () => {
    try {
        await token();
        const r = await fetch('/api/me', { cache: 'no-store' });
        if (r.ok) {
            me = await r.json();
            await load();
        }
        else
            render();
    }
    catch (e) {
        render();
        error(e);
    }
})();
function addMeter() {
    const { d, form } = modal(t().addMeter);
    const address = field(t().address), apartment = field(t().apartment), reference = field(t().reference);
    address.i.maxLength = 160;
    apartment.i.maxLength = 30;
    reference.i.maxLength = 60;
    for (const f of [address, apartment, reference]) {
        f.i.required = true;
        form.append(f.wrapper);
    }
    function choice(label, entries) {
        const w = el('div', 'field'), select = el('select'), l = el('label', '', label);
        select.id = 'choice-' + crypto.randomUUID();
        l.htmlFor = select.id;
        for (const [value, text] of entries) {
            const option = el('option', '', text);
            option.value = value;
            select.append(option);
        }
        w.append(l, select);
        form.append(w);
        return select;
    }
    const kind = choice(t().type, Object.entries(kinds).map(([k, v]) => [k, t()[v]]));
    const unit = choice(t().unit, [['m³', 'm³']]);
    const mode = choice(t().mode, [['manual', t().manual], ['remote', t().remote]]);
    function units() {
        unit.replaceChildren();
        for (const value of kind.value === 'HEATING' ? ['kWh', 'MWh'] : kind.value === 'ELECTRICITY' ? ['kWh'] : ['m³']) {
            const o = el('option', '', value);
            o.value = value;
            unit.append(o);
        }
    }
    kind.onchange = units;
    units();
    const actions = el('div', 'actions'), save = el('button', 'primary', t().addMeter), err = el('p', 'error');
    err.setAttribute('role', 'alert');
    save.type = 'submit';
    actions.append(btn(t().cancel, 'secondary', () => d.close()), save);
    form.append(actions, err);
    form.onsubmit = async (e) => {
        e.preventDefault();
        save.disabled = true;
        err.textContent = '';
        try {
            await api('/api/meters', 'POST', { address: address.i.value, apartment: apartment.i.value, reference: reference.i.value, kind: kind.value, unit: unit.value, manual: mode.value === 'manual' });
            d.close();
            filter = '';
            await load();
            notify(t().meterAdded);
        }
        catch (ex) {
            err.textContent = t()[messages[ex instanceof Error ? ex.message : ''] || 'error'];
        }
        finally {
            save.disabled = false;
        }
    };
}
function withdraw(m) { const { d, form } = modal(x().remove); form.append(el('p', 'lead', x().removeHelp)); const reason = field(t().reason); reason.i.required = true; reason.i.maxLength = 300; if (me?.role === 'MANAGER')
    form.append(reason.wrapper); const a = el('div', 'actions'), save = el('button', 'danger', x().remove), err = el('p', 'error'); save.type = 'submit'; err.setAttribute('role', 'alert'); a.append(btn(t().cancel, 'secondary', () => d.close()), save); form.append(a, err); form.onsubmit = async (e) => { e.preventDefault(); save.disabled = true; try {
    await api(withMonth('/api/meters/' + m.id + '/withdraw'), 'POST', { reason: reason.i.value });
    d.close();
    await load();
    notify(x().removed);
}
catch (ex) {
    err.textContent = errorText(ex);
}
finally {
    save.disabled = false;
} }; }
async function smsInbox() { try {
    const rows = await (await api('/api/sms')).json();
    const { d, form } = modal(x().smsTitle);
    form.append(el('p', 'lead', x().smsHelp));
    const sender = field(x().smsSender), message = field(x().smsText);
    sender.i.required = true;
    sender.i.maxLength = 40;
    message.i.required = true;
    message.i.maxLength = 1000;
    const add = el('button', 'primary', x().smsAdd);
    add.type = 'submit';
    const err = el('p', 'error');
    err.setAttribute('role', 'alert');
    form.append(sender.wrapper, message.wrapper, add, err);
    form.onsubmit = async (e) => { e.preventDefault(); add.disabled = true; try {
        await api('/api/sms', 'POST', { sender: sender.i.value, text: message.i.value });
        d.close();
        await smsInbox();
    }
    catch (ex) {
        err.textContent = errorText(ex);
    }
    finally {
        add.disabled = false;
    } };
    const list = el('div', 'sms-list');
    for (const r of rows) {
        const item = el('section', 'sms-item');
        item.append(el('strong', '', r.sender), el('p', '', r.body));
        const actions = el('div', 'actions');
        actions.append(btn(x().smsRecord, 'secondary', () => { d.close(); resolveSms(r); }), btn(x().smsDismiss, 'plain', async () => { try {
            await api('/api/sms/' + r.id + '/dismiss', 'POST');
            d.close();
            await smsInbox();
        }
        catch (ex) {
            err.textContent = errorText(ex);
        } }));
        item.append(actions);
        list.append(item);
    }
    if (!rows.length)
        list.append(el('p', 'subtle', x().smsEmpty));
    form.append(list, btn(t().close, 'secondary', () => d.close()));
}
catch (e) {
    error(e);
} }
function resolveSms(r) { const { d, form } = modal(x().smsRecord); form.append(el('p', 'lead', r.sender), el('p', 'sms-item', r.body)); const w = el('div', 'field'), l = el('label', '', x().selectMeter), sel = el('select'); sel.id = 'sms-meter'; l.htmlFor = sel.id; sel.required = true; const empty = el('option', '', x().choose); empty.value = ''; sel.append(empty); for (const m of meters.filter(m => m.status === 'MISSING')) {
    const opt = el('option', '', m.address + ' / ' + t().apartment + ' ' + m.apartment + ' / ' + t()[kinds[m.kind]] + ' / ' + m.reference);
    opt.value = String(m.id);
    sel.append(opt);
} w.append(l, sel); const v = field(t().current); v.i.required = true; v.i.inputMode = 'decimal'; const save = el('button', 'primary', t().save); save.type = 'submit'; const err = el('p', 'error'); err.setAttribute('role', 'alert'); form.append(w, v.wrapper, save, btn(t().cancel, 'secondary', () => { d.close(); void smsInbox(); }), err); form.onsubmit = async (e) => { e.preventDefault(); save.disabled = true; try {
    await api('/api/sms/' + r.id + '/record', 'POST', { meterId: Number(sel.value), value: parse(v.i.value), month: selectedMonth });
    d.close();
    await load();
    notify(t().sent);
}
catch (ex) {
    err.textContent = errorText(ex);
}
finally {
    save.disabled = false;
} }; }
