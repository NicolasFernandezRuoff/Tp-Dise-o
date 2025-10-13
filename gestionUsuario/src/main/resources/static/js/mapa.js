document.addEventListener("DOMContentLoaded", () => {
    const map = L.map('map-container').setView([-38.4161, -63.6167], 5);

    // Capa base
    L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; OpenStreetMap &copy; CARTO',
        subdomains: 'abcd',
        maxZoom: 19
    }).addTo(map);

    let hayHechos = false;

    // Si no hay hechos -> marcador random en Argentina
    if (!hayHechos) {
        const lat = -55 + Math.random() * (-21 - (-55));
        const lon = -73 + Math.random() * (-53 - (-73));

        L.marker([lat, lon])
            .addTo(map)
            .bindPopup("<strong>Lugar Random</strong><br/>Argentina");

        map.setView([lat, lon], 6);
    }
});
  