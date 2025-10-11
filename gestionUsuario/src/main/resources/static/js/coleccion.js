document.addEventListener("DOMContentLoaded", () => {
  const toggleBtn = document.getElementById("toggleMapBtn");
  const mapaColumna = document.getElementById("mapaColumna");
  const hechosColumna = document.getElementById("hechosColumna");

  // Mapa inicialmente oculto → columna de hechos ocupa todo el ancho
  hechosColumna.classList.remove("col-lg-8");
  hechosColumna.classList.add("col-12");

  toggleBtn.addEventListener("click", () => {
    const estaOculto = mapaColumna.classList.contains("d-none");

    if (estaOculto) {
      mapaColumna.classList.remove("d-none");
      hechosColumna.classList.remove("col-12");
      hechosColumna.classList.add("col-lg-8");
      toggleBtn.innerHTML = '<i class="bi bi-map"></i> Ocultar Mapa';

      setTimeout(() => {
        if (window.mapaColeccion) {
          window.mapaColeccion.invalidateSize();
        } else {
          console.warn("El mapa aún no está disponible en window.mapaColeccion");
        }
      }, 300);

    } else {
      mapaColumna.classList.add("d-none");
      hechosColumna.classList.remove("col-lg-8");
      hechosColumna.classList.add("col-12");
      toggleBtn.innerHTML = '<i class="bi bi-map"></i> Ver Mapa';
    }
  });
});
