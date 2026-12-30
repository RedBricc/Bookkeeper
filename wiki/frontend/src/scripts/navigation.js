import htmx from 'htmx.org';

const limit = 20;
const notes = new Map();
const pending = new Map();
const sessionChanges = new Set(['/login', '/logout', '/profile/select-character']);
const tabs = window.BroadcastChannel ? new BroadcastChannel('wiki-session') : null;
const swap = {swapStyle: 'innerHTML', swapDelay: 0, settleDelay: 0};

let queue = [];
let stream;
let version;
let expiresAt;
let lastPing;
let navigation = 0;
let lastNote;
let priority;

function clearNotes() {
    version = null;
    lastNote = null;
    queue = [];
    notes.clear();
    for (const {controller} of pending.values()) controller.abort();
    pending.clear();
}

function disconnect() {
    navigation++;
    stream?.close();
    stream = null;
    clearNotes();
}

function active() {
    if (version && (Date.now() >= expiresAt || Date.now() - lastPing > 35000)) {
        disconnect();
        connect();
    }
    return !!version;
}

function connect() {
    if (stream || !window.EventSource || !document.querySelector('#notes[data-navigation]')) return;

    stream = new EventSource('/navigation/events');
    stream.onerror = () => {
        // Keep a pending click alive so it can fall back to a full page when its preload aborts.
        clearNotes();
        if (stream?.readyState === EventSource.CLOSED) stream = null;
    };
    stream.onmessage = ({data}) => {
        lastPing = Date.now();
        if (data === 'ping') return;
        if (data === 'reset') {
            disconnect();
            if (document.querySelector('#notes[data-navigation]')) location.reload();
            return;
        }
        if (data.startsWith('/notes/')) {
            notes.delete(data);
            pending.get(data)?.controller.abort();
            if (location.pathname === data) location.reload();
            return;
        }
        const [current, lifetime] = data.split(':');
        clearNotes();
        version = current;
        expiresAt = Date.now() + Number(lifetime);
        visit();
    };
}

function notePath(link) {
    const path = link?.getAttribute('hx-post');
    return path?.startsWith('/notes/') && path.endsWith('.md') ? path : null;
}

function visit() {
    const note = document.querySelector('#notes[data-navigation]');
    if (!note || !active() || lastNote === note) return;
    lastNote = note;

    // Seed the initial page too. Keep only the replaceable content, never the session or CSRF header.
    if (note.getAttribute('data-navigation') === version && note.hasAttribute('data-version')) {
        const widget = document.querySelector('#content-widget-container');
        const path = location.pathname.replace(/\/$/, '');
        if (path.endsWith('.md') && !notes.has(path)) {
            notes.set(path, '<div id="content-widget-container" hx-swap-oob="innerHTML">' +
                widget.innerHTML + '</div>' + note.outerHTML);
        }
    }

    const available = Array.from(document.querySelectorAll('#related-links a'), notePath);
    queue = [...new Set(available)].filter(path => path && !notes.has(path) && !pending.has(path));
    pump();
}

function pump() {
    if (!active() || document.hidden) return;
    if (priority && queue.includes(priority)) {
        queue.splice(queue.indexOf(priority), 1);
        queue.unshift(priority);
    }
    while (pending.size < limit && queue.length) {
        const path = queue.shift();
        const controller = new AbortController();
        const timeout = setTimeout(() => controller.abort(), 5000);
        const promise = preload(path, controller.signal);
        pending.set(path, {controller, promise});
        promise.finally(() => {
            clearTimeout(timeout);
            if (pending.get(path)?.controller !== controller) return;
            pending.delete(path);
            pump();
        });
    }
}

function requestNote(path, headers, priority, signal) {
    return fetch(path, {
        method: 'POST',
        cache: 'no-store',
        mode: 'same-origin',
        priority,
        headers: {...JSON.parse(document.body.getAttribute('hx-headers')), 'HX-Request': 'true', ...headers},
        signal
    });
}

async function preload(path, signal) {
    try {
        const response = await requestNote(path, {'X-Wiki-Preload': '1'}, path === priority ? 'high' : 'low', signal);
        if (response.status !== 200 || response.redirected || !response.headers.has('X-Wiki-Note-Version')) return;
        const html = await response.text();
        if (!signal.aborted && response.headers.get('X-Wiki-Navigation') === version) notes.set(path, html);
    } catch (error) {
        if (!signal.aborted) console.debug('Note preload failed', error);
    }
}

async function validate(path, sequence) {
    if (sequence !== navigation || !active()) return;
    const scope = version;
    const displayed = document.querySelector('#notes[data-version]');
    if (!displayed) return;

    try {
        const headers = {'X-Wiki-Note-Version': displayed.getAttribute('data-version')};
        const response = await requestNote(path, headers, 'high');
        if (sequence !== navigation || scope !== version || response.status === 204) return;
        if (response.status !== 200 || !response.headers.has('X-Wiki-Navigation')) {
            notes.delete(path);
            if (response.status === 403) location.reload();
            return;
        }

        const html = await response.text();
        if (sequence !== navigation || scope !== version || !displayed.isConnected) return;
        notes.delete(path);
        if (response.headers.get('X-Wiki-Navigation') !== version) disconnect();
        htmx.swap('#main', html, swap);
    } catch (error) {
        console.debug('Note validation failed', error);
    }
}

function prioritize(event) {
    priority = notePath(event.target.closest('a'));
    if (priority && queue.includes(priority)) pump();
}

function show(path, push) {
    if (push) {
        history.replaceState({htmx: true}, '', location.href);
        history.pushState({htmx: true}, '', path);
    }
    htmx.swap('#main', notes.get(path), swap);
    window.scrollTo(0, 0);
    const sequence = navigation;
    requestAnimationFrame(() => validate(path, sequence));
}

document.addEventListener('htmx:beforeRequest', /** @param {CustomEvent} event */ event => {
    const {elt, requestConfig} = event.detail;
    const sequence = ++navigation;
    if (sessionChanges.has(requestConfig.path)) {
        disconnect();
        return;
    }

    const path = notePath(elt);
    if (!path || !active()) return;
    if (notes.has(path)) {
        event.preventDefault();
        show(path, true);
    } else if (pending.has(path)) {
        event.preventDefault();
        pending.get(path).promise.then(() => {
            if (navigation !== sequence) return;
            if (notes.has(path)) show(path, true);
            else location.assign(path);
        });
    } else {
        queue = queue.filter(url => url !== path);
    }
});

document.addEventListener('htmx:beforeOnLoad', ({detail}) => {
    if (sessionChanges.has(detail.requestConfig.path) && detail.xhr.getResponseHeader('HX-Redirect')) {
        tabs?.postMessage('changed');
    }
});

window.addEventListener('popstate', event => {
    navigation++;
    if (event.state?.htmx && active() && notes.has(location.pathname)) {
        event.stopImmediatePropagation();
        show(location.pathname, false);
    }
}, true);

document.addEventListener('htmx:afterSettle', () => {
    if (!document.querySelector('#notes[data-navigation]')) {
        queue = [];
        lastNote = null;
        return;
    }
    connect();
    visit();
});
document.addEventListener('pointerover', prioritize);
document.addEventListener('focusin', prioritize);
document.addEventListener('visibilitychange', pump);
window.addEventListener('load', connect);
window.addEventListener('pagehide', disconnect);
window.addEventListener('pageshow', event => {
    if (event.persisted) location.reload();
});
if (tabs) {
    tabs.onmessage = () => {
        disconnect();
        location.reload();
    };
}
