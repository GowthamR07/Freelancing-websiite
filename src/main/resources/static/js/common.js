// Shared by every page: API calls, safe DOM building, messages and the navigation bar.

// Builds an element. Text is always set with textContent, so user input can never run as HTML.
function el(tag, options = {}, ...children) {
    const node = document.createElement(tag);
    const { text, className, onclick, ...attributes } = options;
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    if (onclick) node.addEventListener('click', onclick);
    for (const [name, value] of Object.entries(attributes)) node.setAttribute(name, value);
    node.append(...children);
    return node;
}

function showMessage(container, text, type) {
    container.replaceChildren(el('div', { className: 'message ' + type, role: 'alert', text }));
}

function csrfToken() {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return match ? decodeURIComponent(match[1]) : null;
}

// Returns parsed JSON, or null for an empty reply. Throws an Error with a readable message otherwise.
async function api(path, { method = 'GET', json, form } = {}) {
    const headers = {};
    let body;
    if (json) {
        headers['Content-Type'] = 'application/json';
        body = JSON.stringify(json);
    } else if (form) {
        body = new URLSearchParams(form);
    }
    if (method !== 'GET') {
        if (!csrfToken()) await fetch('/api/auth/me'); // any reply sets the CSRF cookie
        headers['X-XSRF-TOKEN'] = csrfToken();
    }

    let response;
    try {
        response = await fetch(path, { method, headers, body });
    } catch {
        throw new Error('Could not reach the server. Check your connection and try again.');
    }
    const text = await response.text();
    let data = null;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        throw new Error('The server sent an unexpected reply. Please try again.');
    }
    if (!response.ok) {
        const details = data?.errors ? Object.values(data.errors).join(' ') : data?.detail;
        const error = new Error(details || 'Something went wrong. Please try again.');
        error.status = response.status;
        throw error;
    }
    return data;
}

function login(email, password) {
    return api('/api/auth/login', { method: 'POST', form: { email, password } });
}

// Runs a form's action with the submit button disabled, so a double click cannot send it twice.
function onSubmit(form, messageBox, action) {
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const button = form.querySelector('button[type=submit]');
        button.disabled = true;
        messageBox.replaceChildren();
        try {
            await action(new FormData(form));
        } catch (error) {
            showMessage(messageBox, error.message, 'error');
        } finally {
            button.disabled = false;
        }
    });
}

function formatRupees(amount) {
    return '₹' + Number(amount).toLocaleString('en-IN');
}

function renderNav(user) {
    const links = [['index.html', 'Home'], ['search.html', 'Find Freelancers']];
    if (user) {
        links.push(['dashboard.html', 'My Projects']);
    } else {
        links.push(['freelancer-register.html', 'Become a Freelancer'],
                   ['user-register.html', 'Register as Client'],
                   ['login.html', 'Log in']);
    }
    const current = location.pathname.split('/').pop() || 'index.html';
    const items = links.map(([href, text]) => {
        const link = el('a', { href, text });
        if (href === current) link.className = 'active';
        return el('li', {}, link);
    });
    if (user) {
        items.push(el('li', {}, el('button', {
            type: 'button', className: 'nav-button', text: 'Log out',
            onclick: async () => {
                try {
                    await api('/api/auth/logout', { method: 'POST' });
                } finally {
                    location.href = 'index.html';
                }
            }
        })));
    }
    document.getElementById('navLinks').replaceChildren(...items);
}

// Resolves to the logged-in account, or null. Pages wait for this before showing role-specific parts.
const currentUser = api('/api/auth/me').catch(() => null).then(user => {
    renderNav(user);
    return user;
});
