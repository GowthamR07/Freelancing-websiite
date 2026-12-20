const skillRows = document.getElementById('skillRows');
const LEVELS = { BEGINNER: 'Beginner', INTERMEDIATE: 'Intermediate', ADVANCED: 'Advanced', EXPERT: 'Expert' };

function addSkillRow() {
    const number = skillRows.children.length + 1;
    const name = el('input', { type: 'text', placeholder: 'e.g. Java', maxlength: '50', required: '',
                               'aria-label': 'Skill ' + number });
    const level = el('select', { 'aria-label': 'Level for skill ' + number },
        ...Object.entries(LEVELS).map(([value, text]) => el('option', { value, text })));
    const row = el('div', { className: 'skill-row' }, name, level,
        el('button', {
            type: 'button', className: 'btn btn-outline', text: 'Remove',
            onclick: () => { if (skillRows.children.length > 1) row.remove(); }
        }));
    skillRows.append(row);
}

document.getElementById('addSkill').addEventListener('click', addSkillRow);
addSkillRow();

onSubmit(document.getElementById('freelancerRegisterForm'), document.getElementById('message'), async data => {
    const skills = [...skillRows.children].map(row => ({
        name: row.querySelector('input').value,
        level: row.querySelector('select').value
    }));
    const details = Object.fromEntries(data);
    details.hourlyRate = details.hourlyRate || null;
    await api('/api/freelancers/register', { method: 'POST', json: { ...details, skills } });
    await login(data.get('email'), data.get('password'));
    location.href = 'dashboard.html';
});
