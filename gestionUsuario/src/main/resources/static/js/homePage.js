


// /js/homePage.js

document.addEventListener("DOMContentLoaded", () => {
  console.log("DOM cargado. Inicializando mapas..."); // Agregamos un log para depurar

  // Configurar icono por defecto de Leaflet (evita que los pins no se vean)
  const DefaultIcon = L.icon({
    iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
    shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41]
  });
  L.Marker.prototype.options.icon = DefaultIcon;

  // Recorremos todos los divs con mapas
  const mapas = document.querySelectorAll(".mapa-coleccion");
  console.log(`Se encontraron ${mapas.length} mapas para inicializar.`); // Otro log útil

  mapas.forEach(div => {
    try {
      const ubicacionesRaw = div.dataset.ubicaciones;
      if (!ubicacionesRaw) {
        console.error("El div del mapa no tiene el atributo data-ubicaciones:", div);
        return; // Saltar al siguiente si no hay datos
      }

      const ubicaciones = JSON.parse(ubicacionesRaw);

      // Inicializamos el mapa
      const map = L.map(div.id, { zoomControl: false });

      // Capa base
      L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; OpenStreetMap &copy; CARTO',
        subdomains: 'abcd',
        maxZoom: 19
      }).addTo(map);

      const bounds = [];

      // Agregamos marcadores
      ubicaciones.forEach(u => {
        const lat = parseFloat(u.latitud);
        const lon = parseFloat(u.longitud);
        const titulo = u.titulo || '';

        if (!isNaN(lat) && !isNaN(lon)) {
          L.marker([lat, lon]).addTo(map)
              .bindPopup(titulo ? `<strong>${titulo}</strong>` : '');
          bounds.push([lat, lon]);
        }
      });

      // Ajustamos la vista
      if (bounds.length > 0) {
        map.fitBounds(bounds, { padding: [10, 10] });
      } else {
        // Si no hay ubicaciones, centramos en una vista genérica
        map.setView([20, 0], 2);
      }

      map.scrollWheelZoom.disable();
      console.log(`Mapa ${div.id} inicializado correctamente.`);

    } catch (error) {
      console.error(`Error al inicializar el mapa ${div.id}:`, error);
    }
  });
});

const itemsPorPagina = 4;
let paginaActual = 1;

const container = document.getElementById("cards-container");
const containerPaginas = document.querySelector('#cantidad-paginas');
const prevBtn = document.getElementById("prev-btn");
const nextBtn = document.getElementById("next-btn");


function renderPaginacion() {
  const totalPaginas = Math.ceil(data.length / itemsPorPagina);
  containerPaginas.innerHTML = "";

  for (let i = 1; i <= totalPaginas; i++) {
    const boton = document.createElement("button");
    boton.className = `btn btn-pagina ${i === paginaActual ? 'btn-primary' : 'btn-outline-primary'}`;
    boton.innerText = i;
    boton.addEventListener("click", () => {
      paginaActual = i;
      renderCards();
      renderPaginacion();
    });
    containerPaginas.appendChild(boton);
  }

  prevBtn.disabled = paginaActual === 1;
  nextBtn.disabled = paginaActual === totalPaginas;
}

prevBtn.addEventListener("click", (e) => {
  e.preventDefault();
  if (paginaActual > 1) {
    paginaActual--;
    renderCards();
    renderPaginacion();
  }
});

nextBtn.addEventListener("click", (e) => {
  e.preventDefault();
  const totalPaginas = Math.ceil(data.length / itemsPorPagina);
  if (paginaActual < totalPaginas) {
    paginaActual++;
    renderCards();
    renderPaginacion();
  }
});

// Inicializar
renderCards();
renderPaginacion();

