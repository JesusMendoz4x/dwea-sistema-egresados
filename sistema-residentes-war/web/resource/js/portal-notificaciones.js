(() => {
    const detalle = document.getElementById('portalNotificaciones');
    if (!detalle) return;

    let marcado = false;
    detalle.addEventListener('toggle', () => {
        if (!detalle.open || marcado) return;
        if (detalle.dataset.tieneNoLeidos !== 'true') return;
        marcado = true;
        detalle.dataset.tieneNoLeidos = 'false';

        const boton = document.getElementById('formMarcarAvisosLeidos:btnMarcarAvisosLeidos');
        if (boton) boton.click();

        const badge = detalle.querySelector('.portal-campana-badge');
        if (badge) badge.remove();

        const resumen = detalle.querySelector('summary');
        if (resumen) {
            resumen.setAttribute('aria-label', 'Avisos');
            resumen.setAttribute('title', 'Avisos');
        }
    });

    document.addEventListener('click', evento => {
        if (detalle.open && !detalle.contains(evento.target)) {
            detalle.open = false;
        }
    });

    document.addEventListener('keydown', evento => {
        if (evento.key === 'Escape' && detalle.open) {
            detalle.open = false;
        }
    });
})();
