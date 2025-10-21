// Gráfico de barras para estadísticas por categoría
function crearGraficoCategorias() {
    const ctx = document.getElementById('chartCategorias');
    if (!ctx) return;

    // Procesar datos y consolidar por categoría para evitar duplicaciones
    const datos = estadisticasPorCategoria || [];
    
    // Agrupar por categoría y sumar las cantidades
    const categoriasConsolidadas = {};
    datos.forEach(item => {
        const categoria = item.categoria || 'Sin categoría';
        if (categoriasConsolidadas[categoria]) {
            categoriasConsolidadas[categoria] += item.cantidadHechos || 0;
        } else {
            categoriasConsolidadas[categoria] = item.cantidadHechos || 0;
        }
    });
    
    const labels = Object.keys(categoriasConsolidadas);
    const valores = Object.values(categoriasConsolidadas);

    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Cantidad de Hechos',
                data: valores,
                backgroundColor: [
                    'rgba(54, 162, 235, 0.8)',
                    'rgba(255, 99, 132, 0.8)',
                    'rgba(255, 205, 86, 0.8)',
                    'rgba(75, 192, 192, 0.8)',
                    'rgba(153, 102, 255, 0.8)',
                    'rgba(255, 159, 64, 0.8)',
                    'rgba(199, 199, 199, 0.8)',
                    'rgba(83, 102, 255, 0.8)'
                ],
                borderColor: [
                    'rgba(54, 162, 235, 1)',
                    'rgba(255, 99, 132, 1)',
                    'rgba(255, 205, 86, 1)',
                    'rgba(75, 192, 192, 1)',
                    'rgba(153, 102, 255, 1)',
                    'rgba(255, 159, 64, 1)',
                    'rgba(199, 199, 199, 1)',
                    'rgba(83, 102, 255, 1)'
                ],
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: 'Distribución de Hechos por Categoría',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: {
                    display: false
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
                        text: 'Categorías'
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
document.addEventListener('DOMContentLoaded', crearGraficoCategorias);
