// Filtrado de solicitudes por tipo y estado
document.addEventListener('DOMContentLoaded', function() {
    const filtroTipo = document.getElementById('filtroTipo');
    const filtroEstado = document.getElementById('filtroEstado');
    const solicitudes = document.querySelectorAll('.solicitud-item');

    function aplicarFiltros() {
        const tipoSeleccionado = filtroTipo.value;
        const estadoSeleccionado = filtroEstado.value;

        solicitudes.forEach(solicitud => {
            const tipo = solicitud.getAttribute('data-tipo');
            const estado = solicitud.getAttribute('data-estado');

            let mostrarPorTipo = tipoSeleccionado === 'todas' || tipo === tipoSeleccionado;
            let mostrarPorEstado = estadoSeleccionado === 'todos' || estado === estadoSeleccionado;

            if (mostrarPorTipo && mostrarPorEstado) {
                solicitud.style.display = 'block';
            } else {
                solicitud.style.display = 'none';
            }
        });
    }

    if (filtroTipo) {
        filtroTipo.addEventListener('change', aplicarFiltros);
    }

    if (filtroEstado) {
        filtroEstado.addEventListener('change', aplicarFiltros);
    }

    // Animación suave al cargar
    document.querySelectorAll('.card').forEach((card, index) => {
        setTimeout(() => {
            card.style.opacity = '0';
            card.style.transform = 'translateY(20px)';
            card.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
            
            setTimeout(() => {
                card.style.opacity = '1';
                card.style.transform = 'translateY(0)';
            }, 50);
        }, index * 100);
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
});

// Función para tooltip en hover
document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(element => {
    new bootstrap.Tooltip(element);
});

