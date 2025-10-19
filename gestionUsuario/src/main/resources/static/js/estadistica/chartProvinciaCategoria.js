// Gráfico de barras agrupadas para estadísticas por provincia y categoría
function crearGraficoProvinciaCategoria() {
    const ctx = document.getElementById('chartProvinciaCategoria');
    if (!ctx) return;

    // Procesar datos
    const datos = estadisticasProvinciaCategoria || [];
    
    // Agrupar por provincia
    const provincias = {};
    datos.forEach(item => {
        const provincia = item.nombreProvincia || 'Sin provincia';
        if (!provincias[provincia]) {
            provincias[provincia] = {};
        }
        provincias[provincia][item.categoria?.nombre] = item.cantidadHechos || 0;
    });

    // Obtener todas las categorías únicas
    const todasLasCategorias = [...new Set(datos.map(item => item.categoria?.nombre))];
    const labels = Object.keys(provincias);

    // Crear datasets para cada categoría
    const datasets = [];
    const colores = [
        'rgba(54, 162, 235, 0.8)',
        'rgba(255, 99, 132, 0.8)',
        'rgba(255, 205, 86, 0.8)',
        'rgba(75, 192, 192, 0.8)',
        'rgba(153, 102, 255, 0.8)',
        'rgba(255, 159, 64, 0.8)'
    ];

    todasLasCategorias.forEach((categoria, index) => {
        const valores = labels.map(provincia => provincias[provincia][categoria] || 0);
        
        datasets.push({
            label: categoria,
            data: valores,
            backgroundColor: colores[index % colores.length],
            borderColor: colores[index % colores.length].replace('0.8', '1'),
            borderWidth: 1
        });
    });

    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: datasets
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: 'Hechos por Provincia y Categoría',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: {
                    display: true,
                    position: 'top'
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    stacked: false,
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
document.addEventListener('DOMContentLoaded', crearGraficoProvinciaCategoria);
