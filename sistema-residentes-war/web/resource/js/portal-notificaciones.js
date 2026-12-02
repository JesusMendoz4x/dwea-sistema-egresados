(() => {
    const detalle = document.getElementById('portalNotificaciones');
    if (!detalle)
        return;

    document.addEventListener('click', evento => {
        if (detalle.open && !detalle.contains(evento.target)) {
            detalle.open = false;
        }
    });

    document.addEventListener('keydown', evento => {
        if (detalle.open && evento.key === 'Escape') {
            detalle.open = false;
        }
    });
})();
