// Gráfico de barras para estadísticas por hora y categoría
function crearGraficoHoraCategoria() {
    const ctx = document.getElementById('chartHoraCategoria');
    if (!ctx) return;

    // Procesar datos
    const datos = estadisticasHoraCategoria || [];
    
    // Agrupar por categoría
    const categorias = {};
    datos.forEach(item => {
        const categoria = item.categoria || 'Sin categoría';
        if (!categorias[categoria]) {
            categorias[categoria] = {};
        }
        categorias[categoria][item.hora] = item.cantidadHechos || 0;
    });

    // Crear datasets para cada categoría
    const datasets = [];
    const colores = [
        'rgba(54, 162, 235, 0.8)',
        'rgba(255, 99, 132, 0.8)',
        'rgba(255, 205, 86, 0.8)',
        'rgba(75, 192, 192, 0.8)',
        'rgba(153, 102, 255, 0.8)',
        'rgba(255, 159, 64, 0.8)',
        'rgba(199, 199, 199, 0.8)',
        'rgba(83, 102, 255, 0.8)'
    ];

    let colorIndex = 0;
    Object.keys(categorias).forEach(categoria => {
        // Crear array de valores para todas las horas del día (0-23)
        const valores = Array.from({length: 24}, (_, hora) => {
            return categorias[categoria][hora] || 0;
        });
        
        datasets.push({
            label: categoria,
            data: valores,
            backgroundColor: colores[colorIndex % colores.length],
            borderColor: colores[colorIndex % colores.length].replace('0.8', '1'),
            borderWidth: 1
        });
        colorIndex++;
    });

    // Crear array con todas las horas del día (0-23)
    const todasLasHoras = Array.from({length: 24}, (_, i) => i);

    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: todasLasHoras.map(hora => `${hora}:00`),
            datasets: datasets
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: 'Hechos por Hora del Día y Categoría',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: {
                    display: true,
                    position: 'top'
                },
                tooltip: {
                    callbacks: {
                        title: function(context) {
                            return `Hora: ${context[0].label}`;
                        },
                        label: function(context) {
                            const categoria = context.dataset.label;
                            const cantidad = context.parsed.y;
                            return `${categoria}: ${cantidad} hecho${cantidad !== 1 ? 's' : ''}`;
                        }
                    }
                }
            },
            scales: {
                x: {
                    title: {
                        display: true,
                        text: 'Hora del Día'
                    },
                    grid: {
                        display: false
                    }
                },
                y: {
                    beginAtZero: true,
                    ticks: {
                        stepSize: 1
                    },
                    title: {
                        display: true,
                        text: 'Cantidad de Hechos'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.1)'
                    }
                }
            },
            animation: {
                duration: 2000,
                easing: 'easeInOutQuart'
            },
            interaction: {
                intersect: false,
                mode: 'index'
            }
        }
    });
}

// Inicializar gráfico cuando se carga la página
document.addEventListener('DOMContentLoaded', crearGraficoHoraCategoria);
