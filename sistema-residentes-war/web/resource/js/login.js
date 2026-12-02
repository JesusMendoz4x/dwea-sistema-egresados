(() => {
    document.querySelectorAll('.login-password-toggle').forEach(button => {
        const password = document.getElementById(button.getAttribute('aria-controls'));
        if (!password)
            return;
        button.setAttribute('aria-pressed', 'false');
        button.addEventListener('click', () => {
            const reveal = password.type === 'password';
            password.type = reveal ? 'text' : 'password';
            button.setAttribute('aria-label', reveal ? 'Ocultar contraseña' : 'Mostrar contraseña');
            button.setAttribute('aria-pressed', String(reveal));
            button.classList.toggle('login-password-visible', reveal);
        });
        button.hidden = false;
    });
})();
