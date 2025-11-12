// Filtrado de solicitudes por tipo y estado
document.addEventListener('DOMContentLoaded', function() {
    const filtroTipo = document.getElementById('filtroTipo');
    const filtroEstado = document.getElementById('filtroEstado');
    const filtroFechaDesde = document.getElementById('filtroFechaDesde');
    const solicitudes = document.querySelectorAll('.solicitud-item');

    // Contadores
    const contadorPendientes = document.getElementById('contadorPendientes');
    const contadorAceptadas = document.getElementById('contadorAceptadas');

    function actualizarContadores() {
        let pendientes = 0;
        let aceptadas = 0;

        solicitudes.forEach(solicitud => {
            if (solicitud.style.display !== 'none') {
                const estado = solicitud.getAttribute('data-estado');
                if (estado === 'PENDIENTE') {
                    pendientes++;
                } else if (estado === 'ACEPTADO' || estado === 'ACEPTADO_CON_SUGERENCIA') {
                    aceptadas++;
                }
            }
        });

        if (contadorPendientes) contadorPendientes.textContent = pendientes;
        if (contadorAceptadas) contadorAceptadas.textContent = aceptadas;
    }

    function aplicarFiltros() {
        const tipoSeleccionado = filtroTipo.value;
        const estadoSeleccionado = filtroEstado.value;
        const fechaDesde = filtroFechaDesde.value;

        solicitudes.forEach(solicitud => {
            const tipo = solicitud.getAttribute('data-tipo');
            const estado = solicitud.getAttribute('data-estado');
            const fecha = solicitud.getAttribute('data-fecha'); // Asumiendo que existe

            let mostrarPorTipo = tipoSeleccionado === 'todas' || tipo === tipoSeleccionado;
            let mostrarPorEstado = estadoSeleccionado === 'todos' || estado === estadoSeleccionado;
            let mostrarPorFecha = !fechaDesde || !fecha || fecha >= fechaDesde;

            if (mostrarPorTipo && mostrarPorEstado && mostrarPorFecha) {
                solicitud.style.display = 'block';
            } else {
                solicitud.style.display = 'none';
            }
        });

        actualizarContadores();
    }

    if (filtroTipo) {
        filtroTipo.addEventListener('change', aplicarFiltros);
    }

    if (filtroEstado) {
        filtroEstado.addEventListener('change', aplicarFiltros);
    }

    if (filtroFechaDesde) {
        filtroFechaDesde.addEventListener('change', aplicarFiltros);
    }

    // Inicializar contadores
    actualizarContadores();

    // Animación de entrada progresiva
    document.querySelectorAll('.solicitud-item').forEach((item, index) => {
        item.style.opacity = '0';
        item.style.transform = 'translateX(20px)';
        
        setTimeout(() => {
            item.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
            item.style.opacity = '1';
            item.style.transform = 'translateX(0)';
        }, index * 50);
    });

    // Resaltar la solicitud seleccionada
    const urlParams = new URLSearchParams(window.location.search);
    const idSeleccionado = urlParams.get('id');
    
    if (idSeleccionado) {
        const solicitudActiva = document.querySelector('.list-group-item.active');
        if (solicitudActiva) {
            solicitudActiva.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        }
    }

    // Efecto de pulsación en badges
    document.querySelectorAll('.badge').forEach(badge => {
        badge.addEventListener('mouseenter', function() {
            this.style.transform = 'scale(1.1)';
            this.style.transition = 'transform 0.2s ease';
        });
        
        badge.addEventListener('mouseleave', function() {
            this.style.transform = 'scale(1)';
        });
    });
});

// Función para tooltip
document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(element => {
    new bootstrap.Tooltip(element);
});

// Confirmación antes de aprobar/rechazar
document.querySelectorAll('form button[type="submit"]').forEach(button => {
    button.addEventListener('click', function(e) {
        const form = this.closest('form');
        const action = form.action;
        
        if (action.includes('aprobar') || action.includes('rechazar')) {
            const mensaje = action.includes('aprobar') 
                ? '¿Estás seguro de aprobar esta solicitud?' 
                : '¿Estás seguro de rechazar esta solicitud?';
            
            if (!confirm(mensaje)) {
                e.preventDefault();
            }
        }
    });
});

