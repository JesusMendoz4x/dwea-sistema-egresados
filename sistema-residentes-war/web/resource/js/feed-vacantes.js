(() => {
    const listado = document.getElementById('feedVacantes');
    if (!listado) return;
    const dialogo = document.getElementById('feedImagenDialogo');
    if (dialogo && typeof dialogo.showModal === 'function') {
        const contenedor = dialogo.querySelector('.feed-imagen-completa');
        listado.addEventListener('click', evento => {
            const enlace = evento.target.closest('.feed-vacante-marco');
            if (!enlace || evento.ctrlKey || evento.metaKey || evento.shiftKey || evento.altKey) return;
            evento.preventDefault();

            const imagen = new Image();
            imagen.src = enlace.href;
            imagen.alt = 'Ilustración de la vacante';
            contenedor.replaceChildren(imagen);
            dialogo.showModal();
        });
        dialogo.addEventListener('close', () => contenedor.replaceChildren());
    }

    const tarjetas = [...listado.querySelectorAll('[data-vacante]')];
    if (tarjetas.length === 0) return;

    const filtro = document.querySelector('.feed-solo-favoritos input');
    const vacio = document.querySelector('.feed-favoritos-vacio');
    const error = document.querySelector('.feed-preferencias-error');
    const iconos = {interes: ['♡', '♥'], favorito: ['☆', '★']};

    function actualizarFiltro() {
        for (const tarjeta of tarjetas) {
            const favorito = tarjeta.querySelector('[data-accion="favorito"]');
            tarjeta.hidden = filtro.checked && favorito.getAttribute('aria-pressed') !== 'true';
        }
        vacio.hidden = !filtro.checked || tarjetas.some(tarjeta => !tarjeta.hidden);
    }

    function marcar(boton, activo) {
        boton.setAttribute('aria-pressed', String(activo));
        boton.querySelector('span').textContent = iconos[boton.dataset.accion][Number(activo)];
    }

    try {
        for (const tarjeta of tarjetas) {
            for (const boton of tarjeta.querySelectorAll('[data-accion]')) {
                const clave = [listado.dataset.clave, tarjeta.dataset.vacante, boton.dataset.accion].join(':');
                marcar(boton, localStorage.getItem(clave) === 'true');
                boton.addEventListener('click', () => {
                    const activo = boton.getAttribute('aria-pressed') !== 'true';
                    try {
                        if (activo) localStorage.setItem(clave, 'true');
                        else localStorage.removeItem(clave);
                        marcar(boton, activo);
                        actualizarFiltro();
                        error.hidden = true;
                    } catch {
                        error.hidden = false;
                    }
                });
            }
        }
    } catch {
        error.hidden = false;
        return;
    }

    for (const tarjeta of tarjetas) tarjeta.querySelector('.feed-vacante-acciones').hidden = false;
    filtro.closest('label').hidden = false;
    filtro.addEventListener('change', actualizarFiltro);
    actualizarFiltro();
})();
