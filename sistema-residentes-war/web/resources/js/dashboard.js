(() => {
    // PrimeFaces 5 usa jqPlot; los datos y modelos provienen del controlador Java.
    let pendiente;
    window.addEventListener('resize', () => {
        clearTimeout(pendiente);
        pendiente = setTimeout(() => {
            ['dashboardPublicaciones', 'dashboardAlcance', 'dashboardRegistros', 'dashboardModalidades'].forEach(nombre => {
                const widget = window.PrimeFaces && PrimeFaces.widgets[nombre];
                if (widget && widget.plot && widget.jq.is(':visible'))
                    widget.plot.replot();
            });
        }, 180);
    });
})();
