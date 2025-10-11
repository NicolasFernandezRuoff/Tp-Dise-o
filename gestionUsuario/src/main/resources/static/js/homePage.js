document.addEventListener("DOMContentLoaded", () => {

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
      window.mapaColeccion = map;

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
