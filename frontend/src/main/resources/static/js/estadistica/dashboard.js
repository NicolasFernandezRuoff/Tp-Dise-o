// Funcionalidad principal del dashboard
function aplicarFiltros() {
    const categoriaId = document.getElementById('categoriaSelect').value;
    const coleccionId = document.getElementById('coleccionSelect').value;
    
    // Construir URL con parámetros
    let url = '/estadisticas?';
    const params = new URLSearchParams();
    
    if (categoriaId) {
        params.append('categoriaId', categoriaId);
    }
    if (coleccionId) {
        params.append('coleccionId', coleccionId);
    }
    
    url += params.toString();
    
    // Redirigir con los filtros aplicados
    window.location.href = url;
}

// Función para aplicar filtro solo de categorías
function aplicarFiltroCategorias() {
    const categoriaId = document.getElementById('categoriaSelect').value;
    
    // Construir URL con parámetros
    let url = '/estadisticas';
    
    if (categoriaId) {
        url += '?categoriaId=' + categoriaId;
    }
    
    // Redirigir con el filtro aplicado
    window.location.href = url;
}

// Función para aplicar filtro solo de colecciones
function aplicarFiltroColecciones() {
    const coleccionId = document.getElementById('coleccionSelect').value;
    
    // Construir URL con parámetros
    let url = '/estadisticas';
    
    if (coleccionId) {
        url += '?coleccionId=' + coleccionId;
    }
    
    // Redirigir con el filtro aplicado
    window.location.href = url;
}

// Función para mostrar loading
function mostrarLoading(elemento) {
    const loadingHtml = `
        <div class="loading">
            <div class="spinner"></div>
            Cargando datos...
        </div>
    `;
    elemento.innerHTML = loadingHtml;
}

// Función para mostrar error
function mostrarError(elemento, mensaje) {
    const errorHtml = `
        <div class="error-message">
            Error: ${mensaje}
        </div>
    `;
    elemento.innerHTML = errorHtml;
}

// Función para actualizar gráficos dinámicamente
function actualizarGraficos() {
    // Destruir gráficos existentes si existen
    Chart.helpers.each(Chart.instances, function(instance) {
        instance.destroy();
    });
    
    // Recrear todos los gráficos
    setTimeout(() => {
        if (typeof crearGraficoCategorias === 'function') {
            crearGraficoCategorias();
        }
        if (typeof crearGraficoHoraCategoria === 'function') {
            crearGraficoHoraCategoria();
        }
        if (typeof crearGraficoProvinciaCategoria === 'function') {
            crearGraficoProvinciaCategoria();
        }
        if (typeof crearGraficoProvinciaColeccion === 'function') {
            crearGraficoProvinciaColeccion();
        }
    }, 100);
}

// Función para exportar datos como CSV
function exportarCSV(tipo) {
    const url = `http://localhost:8086/api/estadisticas/csv-export/${tipo}`;
    window.open(url, '_blank');
}

// Función para mostrar estadísticas resumidas
function mostrarResumen() {
    const resumen = {
        totalCategorias: estadisticasPorCategoria ? estadisticasPorCategoria.length : 0,
        totalHechos: estadisticasPorCategoria ? 
            estadisticasPorCategoria.reduce((sum, item) => sum + (item.cantidadHechos || 0), 0) : 0,
        categoriaMasReportada: estadisticasPorCategoria ? 
            estadisticasPorCategoria.reduce((max, item) => 
                (item.cantidadHechos || 0) > (max.cantidadHechos || 0) ? item : max, 
                {categoria: 'N/A', cantidadHechos: 0}
            ) : {categoria: 'N/A', cantidadHechos: 0}
    };
    
    console.log('Resumen de estadísticas:', resumen);
    return resumen;
}

// Función para validar datos
function validarDatos() {
    const errores = [];
    
    if (!estadisticasPorCategoria || estadisticasPorCategoria.length === 0) {
        errores.push('No hay datos de estadísticas por categoría disponibles');
    }
    
    if (errores.length > 0) {
        console.warn('Advertencias de validación:', errores);
        return false;
    }
    
    return true;
}

// Inicialización del dashboard
document.addEventListener('DOMContentLoaded', function() {
    console.log('Dashboard de estadísticas inicializado');
    
    // Validar datos
    if (!validarDatos()) {
        console.warn('Algunos datos pueden no estar disponibles');
    }
    
    // Mostrar resumen
    const resumen = mostrarResumen();
    
    // Configurar eventos
    const btnFiltros = document.querySelector('.btn-filter');
    if (btnFiltros) {
        btnFiltros.addEventListener('click', aplicarFiltros);
    }
    
    // Configurar botones de exportación
    const botonesExport = document.querySelectorAll('.btn-export');
    botonesExport.forEach(boton => {
        boton.addEventListener('click', function(e) {
            e.preventDefault();
            const tipo = this.href.split('/').pop();
            exportarCSV(tipo);
        });
    });
    
    // Configurar teclas de acceso rápido
    document.addEventListener('keydown', function(e) {
        // Ctrl + F para aplicar filtros
        if (e.ctrlKey && e.key === 'f') {
            e.preventDefault();
            aplicarFiltros();
        }
        
        // Ctrl + R para actualizar gráficos
        if (e.ctrlKey && e.key === 'r') {
            e.preventDefault();
            actualizarGraficos();
        }
    });
    
    console.log('Dashboard configurado correctamente');
});

// Función para refrescar datos (útil para actualizaciones periódicas)
function refrescarDatos() {
    window.location.reload();
}

// Función para alternar vista de gráficos
function alternarVistaGraficos() {
    const contenedor = document.querySelector('.chart-container');
    if (contenedor) {
        contenedor.classList.toggle('vista-compacta');
    }
}

// Exportar funciones globales
window.aplicarFiltros = aplicarFiltros;
window.aplicarFiltroCategorias = aplicarFiltroCategorias;
window.aplicarFiltroColecciones = aplicarFiltroColecciones;
window.actualizarGraficos = actualizarGraficos;
window.exportarCSV = exportarCSV;
window.refrescarDatos = refrescarDatos;
window.alternarVistaGraficos = alternarVistaGraficos;
