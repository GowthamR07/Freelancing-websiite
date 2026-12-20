onSubmit(document.getElementById('userRegisterForm'), document.getElementById('message'), async data => {
    await api('/api/users/register', { method: 'POST', json: Object.fromEntries(data) });
    await login(data.get('email'), data.get('password'));
    location.href = 'search.html';
});
