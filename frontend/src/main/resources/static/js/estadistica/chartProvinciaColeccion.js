// Gráfico de barras para estadísticas por provincia y colección
function crearGraficoProvinciaColeccion() {
    const ctx = document.getElementById('chartProvinciaColeccion');
    if (!ctx) {
        console.log('Canvas chartProvinciaColeccion no encontrado');
        return;
    }

    // Procesar datos
    const datos = estadisticasProvinciaColeccion || [];
    
    if (datos.length === 0) {
        console.log('No hay datos de provincia-colección para mostrar');
        return;
    }

    // Obtener todas las provincias únicas
    const provincias = [...new Set(datos.map(item => item.nombreProvincia || 'Sin provincia'))];
    
    // Obtener todas las colecciones únicas
    const colecciones = [...new Set(datos.map(item => item.nombreColeccion || 'Sin colección'))];
    
    // Colores para cada colección
    const coloresBase = [
        'rgba(52, 152, 219, 0.8)',   // Azul
        'rgba(46, 204, 113, 0.8)',   // Verde
        'rgba(155, 89, 182, 0.8)',   // Púrpura
        'rgba(230, 126, 34, 0.8)',   // Naranja
        'rgba(231, 76, 60, 0.8)',    // Rojo
        'rgba(241, 196, 15, 0.8)',   // Amarillo
        'rgba(52, 73, 94, 0.8)',     // Gris oscuro
        'rgba(149, 165, 166, 0.8)'   // Gris claro
    ];
    
    // Crear datasets para cada colección
    const datasets = colecciones.map((coleccion, idx) => {
        const datasetData = provincias.map(provincia => {
            const item = datos.find(d => 
                (d.nombreProvincia || 'Sin provincia') === provincia && 
                (d.nombreColeccion || 'Sin colección') === coleccion
            );
            return item ? item.cantidadHechos : 0;
        });
        
        return {
            label: coleccion,
            data: datasetData,
            backgroundColor: coloresBase[idx % coloresBase.length],
            borderColor: coloresBase[idx % coloresBase.length].replace('0.8', '1'),
            borderWidth: 2
        };
    });

    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: provincias,
            datasets: datasets
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: 'Distribución de Hechos por Provincia y Colección',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: {
                    display: colecciones.length > 1, // Solo mostrar leyenda si hay múltiples colecciones
                    position: 'top'
                },
                tooltip: {
                    callbacks: {
                        title: function(context) {
                            return context[0].label;
                        },
                        label: function(context) {
                            let label = context.dataset.label || '';
                            if (label) {
                                label += ': ';
                            }
                            label += context.parsed.y + ' hecho(s)';
                            return label;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        stepSize: 1
                    },
                    title: {
                        display: true,
                        text: 'Cantidad de Hechos'
                    }
                },
                x: {
                    title: {
                        display: true,
                        text: 'Provincias'
                    }
                }
            },
            animation: {
                duration: 2000,
                easing: 'easeInOutQuart'
            }
        }
    });
}

// Inicializar gráfico cuando se carga la página
document.addEventListener('DOMContentLoaded', crearGraficoProvinciaColeccion);
