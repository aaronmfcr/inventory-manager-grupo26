/* =========================================================
 * Investigación: gráficos con Chart.js
 * La página consume la API REST /api/estadisticas (JSON) con fetch()
 * y dibuja cuatro gráficos. Los textos llegan traducidos desde
 * Thymeleaf mediante atributos data-* de la sección #graficos.
 * ========================================================= */
(function () {
    var seccion = document.getElementById('graficos');
    if (!seccion || typeof Chart === 'undefined') {
        return;
    }
    var t = seccion.dataset;
    var idioma = t.idioma === 'en' ? 'en-US' : 'es-CR';

    /* Colores del prototipo de Figma */
    var TURQUESA = '#25B6D2';
    var NEGRO = '#202224';
    var GRIS = '#979797';
    var ROJO = '#FF0000';

    Chart.defaults.font.family = "'Nunito', 'Segoe UI', Arial, sans-serif";
    Chart.defaults.color = '#202224';

    function colones(valor) {
        return '₡' + Math.round(valor).toString().replace(/\B(?=(\d{3})+(?!\d))/g, ' ');
    }

    function mostrarVacio(idCanvas) {
        var lienzo = document.getElementById(idCanvas).parentElement;
        var aviso = document.createElement('div');
        aviso.className = 'im-grafico-vacio';
        aviso.textContent = t.sinDatos;
        lienzo.appendChild(aviso);
    }

    function obtener(url) {
        return fetch(url, {headers: {'Accept': 'application/json'}}).then(function (r) {
            if (!r.ok) {
                throw new Error('HTTP ' + r.status);
            }
            return r.json();
        });
    }

    /* 1. Ingresos por mes (barras) + unidades vendidas (línea) */
    obtener('/api/estadisticas/ventas-mensuales?meses=12').then(function (datos) {
        var etiquetas = datos.map(function (d) {
            var fecha = new Date(d.anio, d.mes - 1, 1);
            return fecha.toLocaleDateString(idioma, {month: 'short', year: '2-digit'});
        });
        new Chart(document.getElementById('graficoVentas'), {
            data: {
                labels: etiquetas,
                datasets: [
                    {type: 'bar', label: t.ingresos, data: datos.map(function (d) { return d.ingresos; }),
                        backgroundColor: TURQUESA, borderRadius: 6, yAxisID: 'y'},
                    {type: 'line', label: t.unidades, data: datos.map(function (d) { return d.unidades; }),
                        borderColor: NEGRO, backgroundColor: NEGRO, tension: 0.3, yAxisID: 'y1'}
                ]
            },
            options: {
                maintainAspectRatio: false,
                interaction: {mode: 'index', intersect: false},
                plugins: {tooltip: {callbacks: {label: function (c) {
                    return c.dataset.label + ': ' + (c.dataset.yAxisID === 'y' ? colones(c.parsed.y) : c.parsed.y);
                }}}},
                scales: {
                    y: {beginAtZero: true, ticks: {callback: function (v) { return colones(v); }}},
                    y1: {beginAtZero: true, position: 'right', grid: {drawOnChartArea: false}, ticks: {precision: 0}}
                }
            }
        });
    }).catch(function () { mostrarVacio('graficoVentas'); });

    /* 2. Stock por categoría (barras) */
    obtener('/api/estadisticas/stock-categorias').then(function (datos) {
        if (!datos.length) { mostrarVacio('graficoCategorias'); return; }
        new Chart(document.getElementById('graficoCategorias'), {
            type: 'bar',
            data: {
                labels: datos.map(function (d) { return d.categoria; }),
                datasets: [{label: t.stock, data: datos.map(function (d) { return d.stock; }),
                    backgroundColor: TURQUESA, borderRadius: 6}]
            },
            options: {maintainAspectRatio: false, plugins: {legend: {display: false}},
                scales: {y: {beginAtZero: true, ticks: {precision: 0}}}}
        });
    }).catch(function () { mostrarVacio('graficoCategorias'); });

    /* 3. Estado del stock (dona) con los mismos colores de las etiquetas */
    obtener('/api/estadisticas/estado-stock').then(function (d) {
        if (d.enStock + d.stockBajo + d.sinStock === 0) { mostrarVacio('graficoEstado'); return; }
        new Chart(document.getElementById('graficoEstado'), {
            type: 'doughnut',
            data: {
                labels: [t.enStock, t.stockBajo, t.sinStock],
                datasets: [{data: [d.enStock, d.stockBajo, d.sinStock],
                    backgroundColor: [NEGRO, GRIS, ROJO], borderWidth: 2, borderColor: '#fff'}]
            },
            options: {maintainAspectRatio: false, cutout: '60%', plugins: {legend: {position: 'bottom'}}}
        });
    }).catch(function () { mostrarVacio('graficoEstado'); });

    /* 4. Productos más vendidos (barras horizontales) */
    obtener('/api/estadisticas/mas-vendidos?limite=5').then(function (datos) {
        if (!datos.length) { mostrarVacio('graficoMasVendidos'); return; }
        new Chart(document.getElementById('graficoMasVendidos'), {
            type: 'bar',
            data: {
                labels: datos.map(function (d) { return d.producto; }),
                datasets: [{label: t.unidades, data: datos.map(function (d) { return d.unidades; }),
                    backgroundColor: TURQUESA, borderRadius: 6}]
            },
            options: {indexAxis: 'y', maintainAspectRatio: false, plugins: {legend: {display: false}},
                scales: {x: {beginAtZero: true, ticks: {precision: 0}}}}
        });
    }).catch(function () { mostrarVacio('graficoMasVendidos'); });
})();
