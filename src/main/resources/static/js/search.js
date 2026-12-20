const results = document.getElementById('freelancerResults');
const pager = document.getElementById('pager');
const searchForm = document.getElementById('searchForm');
const hireDialog = document.getElementById('hireDialog');
const hireForm = document.getElementById('hireForm');
const hireMessage = document.getElementById('hireMessage');
let selectedFreelancerId = null;

async function search(page = 0) {
    const query = new URLSearchParams({ page });
    const skill = document.getElementById('skillSearch').value.trim();
    const minExperience = document.getElementById('minExperience').value;
    if (skill) query.set('skill', skill);
    if (minExperience) query.set('minExperience', minExperience);
    try {
        const [user, found] = await Promise.all([currentUser, api('/api/freelancers?' + query)]);
        results.replaceChildren(...found.items.map(freelancer => card(freelancer, user)));
        if (found.items.length === 0) {
            results.append(el('p', { text: 'No freelancers match. Try another skill or fewer years.' }));
        }
        renderPager(found);
    } catch (error) {
        pager.replaceChildren();
        showMessage(results, error.message, 'error');
    }
}

function card(freelancer, user) {
    const node = el('div', { className: 'freelancer-card' }, el('h3', { text: freelancer.name }));
    if (freelancer.bio) node.append(el('p', { className: 'bio', text: freelancer.bio }));
    node.append(
        el('div', { className: 'skills' }, ...freelancer.skills.map(skill =>
            el('span', { className: 'skill-tag', text: `${skill.name} · ${skill.level.toLowerCase()}` }))),
        el('div', { className: 'info' },
            info('Experience', freelancer.yearsOfExperience + ' years'),
            info('Rate', freelancer.hourlyRate ? formatRupees(freelancer.hourlyRate) + '/hr' : 'Not set')));
    if (!user) {
        node.append(el('a', { className: 'btn btn-primary btn-block', href: 'login.html', text: 'Log in to hire' }));
    } else if (user.role === 'CLIENT') {
        node.append(el('button', {
            type: 'button', className: 'btn btn-primary btn-block', text: 'Hire',
            onclick: () => openHireDialog(freelancer)
        }));
    }
    return node;
}

function info(label, value) {
    return el('div', { className: 'info-item' },
        el('span', { className: 'label', text: label }), el('span', { className: 'value', text: value }));
}

function renderPager({ page, totalPages }) {
    pager.replaceChildren();
    if (totalPages <= 1) return;
    const button = (text, target, enabled) => {
        const node = el('button', { type: 'button', className: 'btn btn-outline', text, onclick: () => search(target) });
        node.disabled = !enabled;
        return node;
    };
    pager.append(button('Previous', page - 1, page > 0),
        el('span', { text: `Page ${page + 1} of ${totalPages}` }),
        button('Next', page + 1, page + 1 < totalPages));
}

function openHireDialog(freelancer) {
    selectedFreelancerId = freelancer.id;
    document.getElementById('hireTitle').textContent = 'Hire ' + freelancer.name;
    hireForm.reset();
    hireMessage.replaceChildren();
    hireDialog.showModal();
}

searchForm.addEventListener('submit', event => {
    event.preventDefault();
    search();
});
document.getElementById('showAll').addEventListener('click', () => {
    searchForm.reset();
    search();
});
document.getElementById('cancelHire').addEventListener('click', () => hireDialog.close());

onSubmit(hireForm, hireMessage, async data => {
    await api('/api/projects/hire', {
        method: 'POST',
        json: { freelancerId: selectedFreelancerId, ...Object.fromEntries(data) }
    });
    location.href = 'dashboard.html';
});

search();
