// Funcionalidad de búsqueda y filtrado para colecciones
document.addEventListener('DOMContentLoaded', function() {
    const buscarColeccion = document.getElementById('buscarColeccion');
    const filtroAlgoritmo = document.getElementById('filtroAlgoritmo');
    const ordenar = document.getElementById('ordenar');
    const colecciones = document.querySelectorAll('.coleccion-card');

    // Función para aplicar filtros
    function aplicarFiltros() {
        const textoBusqueda = buscarColeccion.value.toLowerCase();
        const algoritmoSeleccionado = filtroAlgoritmo.value.toLowerCase();
        
        colecciones.forEach(coleccion => {
            const titulo = coleccion.getAttribute('data-titulo').toLowerCase();
            const algoritmo = coleccion.getAttribute('data-algoritmo').toLowerCase();
            
            const coincideBusqueda = titulo.includes(textoBusqueda);
            const coincideAlgoritmo = algoritmoSeleccionado === '' || algoritmo.includes(algoritmoSeleccionado);
            
            if (coincideBusqueda && coincideAlgoritmo) {
                coleccion.style.display = 'block';
            } else {
                coleccion.style.display = 'none';
            }
        });
    }

    // Función para ordenar colecciones
    function ordenarColecciones() {
        const criterio = ordenar.value;
        const gridColecciones = document.getElementById('gridColecciones');
        const coleccionesArray = Array.from(colecciones);
        
        coleccionesArray.sort((a, b) => {
            const tituloA = a.getAttribute('data-titulo').toLowerCase();
            const tituloB = b.getAttribute('data-titulo').toLowerCase();
            
            switch(criterio) {
                case 'alfabetico':
                    return tituloA.localeCompare(tituloB);
                case 'recientes':
                    // Si tienes un atributo data-fecha, úsalo aquí
                    return 0; // Por ahora mantiene el orden original
                case 'antiguas':
                    return 0; // Por ahora mantiene el orden original
                default:
                    return 0;
            }
        });
        
        // Reordenar en el DOM
        coleccionesArray.forEach(coleccion => {
            gridColecciones.appendChild(coleccion);
        });
    }

    // Event listeners
    if (buscarColeccion) {
        buscarColeccion.addEventListener('input', aplicarFiltros);
    }

    if (filtroAlgoritmo) {
        filtroAlgoritmo.addEventListener('change', aplicarFiltros);
    }

    if (ordenar) {
        ordenar.addEventListener('change', ordenarColecciones);
    }

    // Animación de las tarjetas al cargar
    colecciones.forEach((coleccion, index) => {
        coleccion.style.opacity = '0';
        coleccion.style.transform = 'translateY(30px)';
        
        setTimeout(() => {
            coleccion.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
            coleccion.style.opacity = '1';
            coleccion.style.transform = 'translateY(0)';
        }, index * 100);
    });

    // Efecto hover mejorado en las tarjetas
    document.querySelectorAll('.hover-card').forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.transition = 'all 0.3s ease';
        });
    });

    // Tooltips de Bootstrap
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Confirmación de eliminación mejorada
    document.querySelectorAll('[data-bs-toggle="modal"]').forEach(button => {
        button.addEventListener('click', function() {
            const modalId = this.getAttribute('data-bs-target');
            const modal = document.querySelector(modalId);
            
            if (modal) {
                // Agregar animación al modal
                modal.addEventListener('shown.bs.modal', function() {
                    this.querySelector('.modal-content').style.animation = 'fadeInUp 0.4s ease';
                });
            }
        });
    });

    // Contador de colecciones visibles
    function actualizarContadorVisibles() {
        const visibles = Array.from(colecciones).filter(c => c.style.display !== 'none').length;
        const total = colecciones.length;
        
        // Puedes mostrar esto en algún lugar si lo deseas
        console.log(`Mostrando ${visibles} de ${total} colecciones`);
    }

    // Actualizar contador al filtrar
    buscarColeccion?.addEventListener('input', actualizarContadorVisibles);
    filtroAlgoritmo?.addEventListener('change', actualizarContadorVisibles);
});

// Función para animar las estadísticas
function animarEstadisticas() {
    const stats = document.querySelectorAll('.stat-box h3');
    
    stats.forEach(stat => {
        const targetValue = parseInt(stat.textContent);
        let currentValue = 0;
        const increment = Math.ceil(targetValue / 20);
        
        const timer = setInterval(() => {
            currentValue += increment;
            if (currentValue >= targetValue) {
                currentValue = targetValue;
                clearInterval(timer);
            }
            stat.textContent = currentValue;
        }, 50);
    });
}

// Ejecutar animación de estadísticas cuando sea visible
const statsSection = document.querySelector('.row.mt-5');
if (statsSection) {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                animarEstadisticas();
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.5 });
    
    observer.observe(statsSection);
}

