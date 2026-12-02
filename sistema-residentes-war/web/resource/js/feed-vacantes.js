(() => {
    const listado = document.getElementById('feedVacantes');
    if (!listado)
        return;
    const dialogo = document.getElementById('feedImagenDialogo');
    if (dialogo && typeof dialogo.showModal === 'function') {
        const contenedor = dialogo.querySelector('.feed-imagen-completa');
        listado.addEventListener('click', evento => {
            const enlace = evento.target.closest('.feed-vacante-marco');
            if (!enlace || evento.ctrlKey || evento.metaKey || evento.shiftKey || evento.altKey)
                return;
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
    if (tarjetas.length === 0)
        return;

    // La interfaz solo detecta visibilidad; Java valida y guarda la medición.
    if ('IntersectionObserver' in window && typeof window.registrarAlcanceVacantes === 'function') {
        const temporizadores = new Map();
        const pendientes = new Set();
        let envio;
        const observador = new IntersectionObserver(entradas => {
            for (const entrada of entradas) {
                const tarjeta = entrada.target;
                clearTimeout(temporizadores.get(tarjeta));
                temporizadores.delete(tarjeta);
                if (!entrada.isIntersecting || entrada.intersectionRatio < .25 || document.hidden)
                    continue;
                temporizadores.set(tarjeta, setTimeout(() => {
                    if (document.hidden)
                        return;
                    pendientes.add(tarjeta.dataset.vacante);
                    observador.unobserve(tarjeta);
                    clearTimeout(envio);
                    envio = setTimeout(() => {
                        const ids = [...pendientes];
                        pendientes.clear();
                        for (let i = 0; i < ids.length; i += 50) {
                            window.registrarAlcanceVacantes([{name: 'vacantesVistas', value: ids.slice(i, i + 50).join(',')}]);
                        }
                    }, 250);
                }, 1000));
            }
        }, {threshold: [0, .25]});
        tarjetas.forEach(tarjeta => observador.observe(tarjeta));
        document.addEventListener('visibilitychange', () => {
            temporizadores.forEach(clearTimeout);
            temporizadores.clear();
            if (!document.hidden)
                tarjetas.forEach(tarjeta => {
                    observador.unobserve(tarjeta);
                    observador.observe(tarjeta);
                });
        });
    }

    const buscar = document.getElementById('feedBuscar');
    const lugar = document.getElementById('feedLugar');
    const empresa = document.getElementById('feedEmpresa');
    const panelFiltros = document.getElementById('feedFiltros');
    const cabecera = document.getElementById('cabeceraPortal');
    const favoritos = document.getElementById('feedFavoritos');
    const meGusta = document.getElementById('feedMeGusta');
    const cierranPronto = document.getElementById('feedCierranPronto');
    const vacio = document.getElementById('feedSinCoincidencias');
    const error = document.querySelector('.feed-preferencias-error');
    const iconos = {interes: ['♡', '♥'], favorito: ['☆', '★']};

    function normalizar(texto) {
        return texto.trim().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    const entradas = tarjetas.map(tarjeta => {
        const leer = selector => tarjeta.querySelector(selector).textContent.trim();
        const ubicacion = leer('.feed-vacante-lugar');
        const nombreEmpresa = leer('.feed-vacante-empresa');
        return {
            tarjeta,
            ubicacion,
            claveLugar: normalizar(ubicacion),
            nombreEmpresa,
            idEmpresa: tarjeta.dataset.empresa,
            texto: normalizar([leer('.feed-vacante-puesto dd'), nombreEmpresa, ubicacion].join(' ')),
            favorito: tarjeta.querySelector('[data-accion="favorito"]'),
            interes: tarjeta.querySelector('[data-accion="interes"]')
        };
    });

    function agregarOpciones(selector, campo, campoClave) {
        const nombres = new Map();
        for (const entrada of entradas) {
            const nombre = entrada[campo];
            const clave = entrada[campoClave];
            if (clave && !nombres.has(clave))
                nombres.set(clave, nombre);
        }
        for (const [clave, nombre] of [...nombres].sort((a, b) => a[1].localeCompare(b[1], 'es'))) {
            selector.add(new Option(nombre, clave));
        }
    }

    agregarOpciones(lugar, 'ubicacion', 'claveLugar');
    agregarOpciones(empresa, 'nombreEmpresa', 'idEmpresa');

    const empresaConsultada = new URLSearchParams(window.location.search).get('empresa');
    if (empresaConsultada && /^\d+$/.test(empresaConsultada)) {
        if (![...empresa.options].some(opcion => opcion.value === empresaConsultada)) {
            empresa.add(new Option('Empresa sin vacantes vigentes', empresaConsultada));
        }
        empresa.value = empresaConsultada;
    }

    function actualizarFiltro() {
        const terminos = normalizar(buscar.value).split(/\s+/).filter(Boolean);
        for (const entrada of entradas) {
            entrada.tarjeta.hidden = !terminos.every(termino => entrada.texto.includes(termino))
                    || (lugar.value !== '' && normalizar(entrada.ubicacion) !== lugar.value)
                    || (empresa.value !== '' && entrada.idEmpresa !== empresa.value)
                    || (favoritos.checked && entrada.favorito.getAttribute('aria-pressed') !== 'true')
                    || (meGusta.checked && entrada.interes.getAttribute('aria-pressed') !== 'true')
                    || (cierranPronto.checked && entrada.tarjeta.dataset.cierraPronto !== 'true');
        }
        vacio.hidden = tarjetas.some(tarjeta => !tarjeta.hidden);
    }

    const botonFiltros = document.getElementById('feedAlternarFiltros');
    const opcionesFiltros = document.getElementById('feedOpcionesFiltros');
    botonFiltros.addEventListener('click', () => {
        const ocultar = botonFiltros.getAttribute('aria-expanded') === 'true';
        panelFiltros.classList.toggle('feed-filtros-colapsado', ocultar);
        opcionesFiltros.inert = ocultar;
        botonFiltros.setAttribute('aria-expanded', String(!ocultar));
        const etiqueta = ocultar ? 'Mostrar filtros' : 'Ocultar filtros';
        botonFiltros.setAttribute('aria-label', etiqueta);
        botonFiltros.title = etiqueta;
    });

    panelFiltros.hidden = false;
    if (cabecera) {
        const ajustarPanel = () => {
            panelFiltros.style.setProperty('--feed-altura-navbar', cabecera.getBoundingClientRect().height + 'px');
        };
        ajustarPanel();
        if (typeof ResizeObserver === 'function')
            new ResizeObserver(ajustarPanel).observe(cabecera);
        else
            window.addEventListener('resize', ajustarPanel);
    }
    buscar.closest('.feed-busqueda').hidden = false;
    function aplicarFiltros() {
        listado.classList.add('feed-animaciones');
        actualizarFiltro();
    }

    buscar.addEventListener('input', aplicarFiltros);
    for (const filtro of [lugar, empresa, favoritos, meGusta, cierranPronto]) {
        filtro.addEventListener('change', aplicarFiltros);
    }

    function marcar(boton, activo) {
        boton.setAttribute('aria-pressed', String(activo));
        boton.querySelector('span').textContent = iconos[boton.dataset.accion][Number(activo)];
    }

    let meGustaPendiente = null;
    window.finalizarMeGustaVacante = (respuesta) => {
        if (!meGustaPendiente)
            return;
        const {boton, activo} = meGustaPendiente;
        meGustaPendiente = null;
        boton.disabled = false;
        if (respuesta?.meGustaGuardado) {
            marcar(boton, activo);
            aplicarFiltros();
            error.hidden = true;
        } else {
            error.hidden = false;
        }
    };

    for (const tarjeta of tarjetas) {
        const boton = tarjeta.querySelector('[data-accion="interes"]');
        marcar(boton, boton.getAttribute('aria-pressed') === 'true');
        boton.addEventListener('click', () => {
            if (meGustaPendiente)
                return;
            const activo = boton.getAttribute('aria-pressed') !== 'true';
            meGustaPendiente = {boton, activo};
            boton.disabled = true;
            window.guardarMeGustaVacante([
                {name: 'vacanteMeGusta', value: tarjeta.dataset.vacante},
                {name: 'activarMeGusta', value: String(activo)}
            ]);
        });
    }

    try {
        for (const tarjeta of tarjetas) {
            for (const boton of tarjeta.querySelectorAll('[data-accion="favorito"]')) {
                const clave = [listado.dataset.clave, tarjeta.dataset.vacante, boton.dataset.accion].join(':');
                marcar(boton, localStorage.getItem(clave) === 'true');
                boton.addEventListener('click', () => {
                    const activo = boton.getAttribute('aria-pressed') !== 'true';
                    try {
                        if (activo)
                            localStorage.setItem(clave, 'true');
                        else
                            localStorage.removeItem(clave);
                        marcar(boton, activo);
                        aplicarFiltros();
                        error.hidden = true;
                    } catch {
                        error.hidden = false;
                    }
                });
            }
        }
    } catch {
        error.hidden = false;
        favoritos.checked = false;
        favoritos.disabled = true;
    }

    for (const tarjeta of tarjetas)
        tarjeta.querySelector('.feed-vacante-acciones').hidden = false;
    actualizarFiltro();
})();

document.getElementById('feedVacantes')?.addEventListener('click', (evento) => {
    const abrir = evento.target.closest('[data-abrir-comentarios]');
    if (abrir) {
        const dialogo = document.getElementById(abrir.getAttribute('aria-controls'));
        if (dialogo && !dialogo.open)
            dialogo.showModal();
    }
    const cerrar = evento.target.closest('[data-cerrar-comentarios]');
    if (cerrar)
        cerrar.closest('dialog').close();
});
