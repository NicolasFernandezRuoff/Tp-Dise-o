document.addEventListener("DOMContentLoaded", () => {
  const DefaultIcon = L.icon({
    iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
    shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41]
  });
  L.Marker.prototype.options.icon = DefaultIcon;

  const mapas = document.querySelectorAll(".mapa-coleccion");
  const instanciasMapas = {}; // guardamos cada mapa por ID

  mapas.forEach(div => {
    try {
      const ubicacionesRaw = div.dataset.ubicaciones;
      if (!ubicacionesRaw) {
        console.warn("Mapa sin data-ubicaciones:", div);
        return;
      }

      const ubicaciones = JSON.parse(ubicacionesRaw);
      const mapId = div.id;

      console.log(ubicacionesRaw);

      // Si el mapa ya existe, lo eliminamos (previene error "already initialized")
      if (instanciasMapas[mapId]) {
        instanciasMapas[mapId].remove();
      }

      const map = L.map(mapId, { zoomControl: false });

      L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; OpenStreetMap &copy; CARTO',
        subdomains: 'abcd',
        maxZoom: 19
      }).addTo(map);

      const bounds = [];

      ubicaciones.forEach(u => {
        const lat = parseFloat(u.latitud);
        const lon = parseFloat(u.longitud);
        const titulo = u.titulo || '';

        if (!isNaN(lat) && !isNaN(lon)) {
          L.marker([lat, lon])
              .addTo(map)
              .bindPopup(titulo ? `<strong>${titulo}</strong>` : '');
          bounds.push([lat, lon]);
        }
      });

      if (bounds.length > 0) {
        map.fitBounds(bounds, { padding: [10, 10] });
      } else {
        map.setView([0, 0], 2);
      }

      map.scrollWheelZoom.disable();
      instanciasMapas[mapId] = map;

      console.log(`Mapa ${mapId} inicializado correctamente.`);

    } catch (error) {
      console.error("Error al inicializar mapa:", error);
    }
  });
});
