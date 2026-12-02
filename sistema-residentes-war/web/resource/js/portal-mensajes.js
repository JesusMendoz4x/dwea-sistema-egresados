(() => {
    const abrir = document.getElementById('abrirMensajes');
    const panel = document.getElementById('portalPanelMensajes');
    if (!abrir || !panel)
        return;

    const cerrar = document.getElementById('cerrarMensajes');
    const marco = document.getElementById('portalMensajesMarco');
    const cargando = document.getElementById('portalMensajesCargando');

    function actualizarChat(visible) {
        const ventana = marco.contentWindow;
        const poll = ventana && typeof ventana.PF === 'function' && ventana.PF('pollChat');
        if (poll) {
            if (visible && !poll.isActive())
                poll.start();
            if (!visible && poll.isActive())
                poll.stop();
        }
    }

    function mostrar(visible, urlPersonalizada) {
        panel.classList.toggle('portal-panel-mensajes-abierto', visible);
        panel.inert = !visible;
        panel.setAttribute('aria-hidden', String(!visible));
        abrir.setAttribute('aria-expanded', String(visible));

        if (visible && urlPersonalizada) {
            cargando.hidden = false;
            marco.src = urlPersonalizada;
        } else if (visible && !marco.hasAttribute('src')) {
            cargando.hidden = false;
            marco.src = marco.dataset.src;
        }
        actualizarChat(visible);
        if (visible)
            cerrar.focus({preventScroll: true});
        else
            abrir.focus({preventScroll: true});
    }

    function abrirConContacto(idContacto, contexto) {
        if (!idContacto) {
            mostrar(true);
            return;
        }
        const params = new URLSearchParams();
        params.set('contacto', String(idContacto));
        if (contexto)
            params.set('contexto', contexto);
        params.set('_t', String(Date.now()));
        mostrar(true, marco.dataset.src + '?' + params.toString());
    }

    window.PortalMensajes = {abrirConContacto};

    document.addEventListener('click', evento => {
        const disparador = evento.target.closest('[data-chat-contacto]');
        if (!disparador)
            return;
        evento.preventDefault();
        abrirConContacto(disparador.dataset.chatContacto, disparador.dataset.chatContexto || '');
    });

    function escapar(evento) {
        if (evento.key === 'Escape' && abrir.getAttribute('aria-expanded') === 'true') {
            evento.preventDefault();
            mostrar(false);
        }
    }

    abrir.addEventListener('click', evento => {
        if (evento.ctrlKey || evento.metaKey || evento.shiftKey || evento.altKey)
            return;
        evento.preventDefault();
        mostrar(abrir.getAttribute('aria-expanded') !== 'true');
    });
    cerrar.addEventListener('click', () => mostrar(false));
    document.addEventListener('keydown', escapar);
    marco.addEventListener('load', () => {
        // El documento inicial vacío también puede emitir load.
        if (!marco.hasAttribute('src'))
            return;
        cargando.hidden = true;
        actualizarChat(abrir.getAttribute('aria-expanded') === 'true');
        if (marco.contentDocument)
            marco.contentDocument.addEventListener('keydown', escapar);
    });
})();
