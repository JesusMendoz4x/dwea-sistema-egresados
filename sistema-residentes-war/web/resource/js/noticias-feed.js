window.NoticiasFeed = (function () {
    function estaEscribiendo() {
        var activo = document.activeElement;
        if (!activo)
            return false;
        var etiqueta = activo.tagName ? activo.tagName.toUpperCase() : '';
        if (etiqueta !== 'TEXTAREA' && etiqueta !== 'INPUT')
            return false;
        return Boolean(activo.closest('#noticiasForm') || activo.closest('#busquedaNoticiasForm'));
    }
    return {estaEscribiendo: estaEscribiendo};
}());
