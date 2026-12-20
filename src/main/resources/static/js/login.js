onSubmit(document.getElementById('loginForm'), document.getElementById('message'), async data => {
    await login(data.get('email'), data.get('password'));
    location.href = 'dashboard.html';
});
