// Gráfico de torta para estadísticas de spam
document.addEventListener('DOMContentLoaded', function() {
    const ctx = document.getElementById('chartSpam');
    
    if (!ctx) {
        console.log('Canvas chartSpam no encontrado');
        return;
    }
    
    // Obtener los datos del servidor (inyectados por Thymeleaf)
    const estadisticasSpam = window.estadisticasSpam || [];
    
    if (!estadisticasSpam || estadisticasSpam.length === 0) {
        console.log('No hay datos de spam disponibles');
        return;
    }
    
    const data = estadisticasSpam[0];
    const cantidadSpam = data.cantidadSpam || 0;
    const cantidadTotal = data.cantidadSolicitudes || 0;
    const cantidadLimpias = cantidadTotal - cantidadSpam;
    
    // Calcular porcentajes
    const porcentajeSpam = cantidadTotal > 0 ? ((cantidadSpam / cantidadTotal) * 100).toFixed(1) : 0;
    const porcentajeLimpias = cantidadTotal > 0 ? ((cantidadLimpias / cantidadTotal) * 100).toFixed(1) : 0;
    
    // Crear el gráfico de torta
    new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Solicitudes Limpias', 'Solicitudes Spam'],
            datasets: [{
                label: 'Cantidad',
                data: [cantidadLimpias, cantidadSpam],
                backgroundColor: [
                    'rgba(39, 174, 96, 0.8)',  // Verde para limpias
                    'rgba(231, 76, 60, 0.8)'   // Rojo para spam
                ],
                borderColor: [
                    'rgba(39, 174, 96, 1)',
                    'rgba(231, 76, 60, 1)'
                ],
                borderWidth: 2,
                hoverOffset: 15
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        padding: 20,
                        font: {
                            size: 13,
                            weight: '500'
                        },
                        usePointStyle: true,
                        pointStyle: 'circle'
                    }
                },
                title: {
                    display: false
                },
                tooltip: {
                    backgroundColor: 'rgba(0, 0, 0, 0.8)',
                    padding: 12,
                    titleFont: {
                        size: 14,
                        weight: 'bold'
                    },
                    bodyFont: {
                        size: 13
                    },
                    callbacks: {
                        label: function(context) {
                            const label = context.label || '';
                            const value = context.parsed || 0;
                            const total = context.dataset.data.reduce((a, b) => a + b, 0);
                            const percentage = total > 0 ? ((value / total) * 100).toFixed(1) : 0;
                            return `${label}: ${value} (${percentage}%)`;
                        }
                    }
                }
            },
            animation: {
                animateRotate: true,
                animateScale: true,
                duration: 1000
            }
        }
    });
    
    console.log('Gráfico de spam creado con éxito');
    console.log('Spam:', cantidadSpam, '-', porcentajeSpam + '%');
    console.log('Limpias:', cantidadLimpias, '-', porcentajeLimpias + '%');
});

