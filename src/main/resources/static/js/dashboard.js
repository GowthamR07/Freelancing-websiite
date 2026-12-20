const list = document.getElementById('projects');
const message = document.getElementById('message');
const STATUS_TEXT = { PENDING: 'Pending', IN_PROGRESS: 'In progress', COMPLETED: 'Completed', CANCELLED: 'Cancelled' };

async function load() {
    const user = await currentUser;
    if (!user) {
        location.href = 'login.html';
        return;
    }
    document.getElementById('heading').textContent =
        user.role === 'CLIENT' ? 'Projects you requested' : 'Work requests for you';
    try {
        const projects = await api('/api/projects');
        list.replaceChildren(...projects.map(project => card(project, user.role)));
        if (projects.length === 0) {
            list.append(el('p', { text: user.role === 'CLIENT'
                ? 'No projects yet. Find a freelancer to send your first request.'
                : 'No requests yet. They appear here when a client hires you.' }));
        }
    } catch (error) {
        showMessage(message, error.message, 'error');
    }
}

function card(project, role) {
    const other = role === 'CLIENT' ? project.freelancer : project.client;
    const otherLabel = role === 'CLIENT' ? 'Freelancer' : 'Client';
    return el('article', { className: 'project-card' },
        el('div', { className: 'project-head' },
            el('h3', { text: project.title }),
            el('span', { className: 'status status-' + project.status.toLowerCase(), text: STATUS_TEXT[project.status] })),
        el('p', { text: project.description }),
        el('p', { className: 'project-meta', text:
            `${formatRupees(project.budget)} · ${otherLabel}: ${other.name} · ${other.email} · ${other.phone}` }),
        el('div', { className: 'project-actions' }, ...project.nextStatuses.map(next => actionButton(project, next, role))));
}

function actionButton(project, next, role) {
    const text = { IN_PROGRESS: 'Accept', COMPLETED: 'Mark completed',
                   CANCELLED: role === 'FREELANCER' ? 'Decline' : 'Cancel project' }[next];
    return el('button', {
        type: 'button', text, className: 'btn ' + (next === 'CANCELLED' ? 'btn-outline' : 'btn-primary'),
        onclick: async event => {
            if (next === 'CANCELLED' && !confirm(`${text}: "${project.title}"? This cannot be undone.`)) return;
            event.target.disabled = true;
            message.replaceChildren();
            try {
                await api(`/api/projects/${project.id}/status`, { method: 'PUT', json: { status: next } });
            } catch (error) {
                showMessage(message, error.message, 'error');
            }
            load();
        }
    });
}

load();
