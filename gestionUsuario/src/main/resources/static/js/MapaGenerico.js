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
  const instanciasMapas = {};

  mapas.forEach(div => {
    try {
      const ubicacionesRaw = div.dataset.ubicaciones;
      if (!ubicacionesRaw) return console.warn("Mapa sin data-ubicaciones:", div);

      const ubicaciones = JSON.parse(ubicacionesRaw);
      const mapId = div.id;

      if (instanciasMapas[mapId]) instanciasMapas[mapId].remove();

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
        if (isNaN(lat) || isNaN(lon)) return;

        const titulo = u.titulo || '';
        const descripcion = u.descripcion || '';
        const imagen = u.imagen || '/img/no-image.png';
        const idHecho = u.idHecho;
        const idColeccion = u.idColeccion;

        const popupContent = `
          <div class="popup-mapa">
            <h4 class="popup-titulo">${titulo}</h4>
            <div class="popup-imagen">
              <img src="${imagen}" 
                   alt="imagen"
                   onclick="window.open('${imagen}', '_blank')" />
            </div>
            <p class="popup-descripcion">${descripcion}</p>
            <a class="popup-boton leter-btn-mapa" 
               href="/colecciones/${idColeccion}/hecho/${idHecho}" 
               target="_blank">
               Ver detalle
            </a>
          </div>
        `;

        L.marker([lat, lon])
            .addTo(map)
            .bindPopup(popupContent);

        bounds.push([lat, lon]);
      });

      if (bounds.length > 0) {
        map.fitBounds(bounds, { padding: [10, 10] });
      } else {
        map.setView([0, 0], 2);
      }

      map.scrollWheelZoom.disable();
      instanciasMapas[mapId] = map;
      document.dispatchEvent(new CustomEvent("mapaInicializado", { detail: { id: mapId, map } }));
      console.log(`Mapa ${mapId} inicializado correctamente.`);
    } catch (error) {
      console.error("Error al inicializar mapa:", error);
    }
  });
});
