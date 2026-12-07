const $ = (id) => document.getElementById(id);
let trees = [];

/** Creeaza un element DOM; textul se pune ca text, nu ca HTML. */
function h(tag, attrs = {}, ...children) {
    const el = document.createElement(tag);
    for (const [key, value] of Object.entries(attrs)) {
        if (key === 'class') el.className = value;
        else if (key.startsWith('on')) el.addEventListener(key.slice(2), value);
        else el.setAttribute(key, value);
    }
    for (const child of children) el.append(child);
    return el;
}

function showMessage(text, isError = false) {
    const box = $('message');
    box.textContent = text;
    box.className = 'message' + (isError ? ' error' : '');
    setTimeout(() => box.classList.add('hidden'), 4000);
}

async function api(path, options) {
    const res = await fetch('/api' + path, options);
    if (!res.ok) {
        if (res.status === 400) throw new Error('Date invalide: verifica nivelurile (1-5), scorul (0-10) si campurile obligatorii.');
        if (res.status === 404) throw new Error('Elementul nu exista.');
        throw new Error('Eroare ' + res.status);
    }
    return res.json();
}

function post(path, body) {
    return api(path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
}

/* ---------- <view> ---------- */

async function refresh() {
    const suites = await api('/suites');
    trees = await Promise.all(suites.map((s) => api('/suites/' + s.id + '/tree')));
    renderTree();
    fillSelects();
}

function summaryButton(kind, id) {
    return h('button', {
        type: 'button',
        class: 'small',
        onclick: (e) => { e.preventDefault(); loadSummary(kind, id); }
    }, 'Summary');
}

function renderCase(c) {
    const d = c.details;
    return h('div', { class: 'case ' + (d.correct ? 'ok' : 'bad') },
        h('strong', {}, c.name),
        h('div', { class: 'meta' },
            `Nivel asteptat: ${d.expectedLevel} | LLM: ${d.llmLevel} | Scor: ${d.score} | ` +
            (d.correct ? 'corect' : 'gresit')),
        d.llmOutput ? h('div', { class: 'output' }, 'Raspuns LLM: ' + d.llmOutput) : '');
}

function renderScenario(sc) {
    return h('details', { open: '' },
        h('summary', {}, h('strong', {}, sc.name), ' ',
            h('span', { class: 'tag' }, 'scenariu'), summaryButton('scenarios', sc.id)),
        ...sc.children.map(renderCase));
}

function renderTree() {
    const root = $('tree');
    root.replaceChildren();
    if (trees.length === 0) {
        root.append(h('p', { class: 'empty' }, 'Nu exista nicio suita. Adauga una din formularul din stanga.'));
        return;
    }
    for (const suite of trees) {
        root.append(h('details', { open: '' },
            h('summary', {}, h('strong', {}, suite.name), ' ',
                h('span', { class: 'tag' }, 'suita'), summaryButton('suites', suite.id)),
            suite.details.description ? h('p', { class: 'desc' }, suite.details.description) : '',
            ...suite.children.map(renderScenario)));
    }
}

function fillSelects() {
    const suiteSelect = $('suite-select');
    const scenarioSelect = $('scenario-select');
    suiteSelect.replaceChildren(
        ...trees.map((s) => h('option', { value: s.id }, s.name)));
    scenarioSelect.replaceChildren(
        ...trees.flatMap((s) => s.children.map(
            (sc) => h('option', { value: sc.id }, s.name + ' / ' + sc.name))));
}

/* ---------- <summary> ---------- */

async function loadSummary(kind, id) {
    try {
        const s = await api(`/${kind}/${id}/summary`);
        const rows = [['Nod', `${s.name} (${s.type})`]];
        if (s.type === 'SUITE') rows.push(['Numar de scenarii', s.scenarioCount]);
        rows.push(['Numar de cazuri', s.caseCount]);
        rows.push(['Scor mediu', s.averageScore]);
        rows.push(['Acuratete', s.accuracyPercent + '%']);
        if (s.bestScenario) rows.push(['Cel mai bun scenariu', s.bestScenario]);
        if (s.worstScenario) rows.push(['Cel mai slab scenariu', s.worstScenario]);

        $('summary').replaceChildren(h('table', {},
            ...rows.map(([label, value]) => h('tr', {}, h('td', {}, label), h('td', {}, String(value))))));
    } catch (err) {
        showMessage(err.message, true);
    }
}

/* ---------- <add> ---------- */

async function submitForm(event, action, okText) {
    event.preventDefault();
    const form = event.target;
    const data = Object.fromEntries(new FormData(form).entries());
    try {
        await action(data);
        form.reset();
        await refresh();
        showMessage(okText);
    } catch (err) {
        showMessage(err.message, true);
    }
}

$('suite-form').addEventListener('submit', (e) =>
    submitForm(e, (d) => post('/suites', { name: d.name, description: d.description }),
        'Suita a fost adaugata.'));

$('scenario-form').addEventListener('submit', (e) =>
    submitForm(e, (d) => post(`/suites/${d.suiteId}/scenarios`, { name: d.name }),
        'Scenariul a fost adaugat.'));

$('case-form').addEventListener('submit', (e) =>
    submitForm(e, (d) => post(`/scenarios/${d.scenarioId}/cases`, {
        patientDescription: d.patientDescription,
        expectedLevel: Number(d.expectedLevel),
        llmOutput: d.llmOutput,
        llmLevel: Number(d.llmLevel),
        score: Number(d.score)
    }), 'Cazul a fost adaugat.'));

refresh().catch((err) => showMessage(err.message, true));