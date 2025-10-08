// ==========================
// MANEJO DE ARCHIVO + PREVIEW
// ==========================
const fileInput = document.getElementById("fileUpload");
const previewImg = document.getElementById("preview-img");
const placeholder = document.getElementById("preview-placeholder");

fileInput.addEventListener("change", (e) => {
  const file = e.target.files[0];

  if (!file) {
    // No se cargó imagen → volver a mostrar placeholder
    previewImg.src = "";
    previewImg.style.display = "none";
    placeholder.style.display = "block";
    return;
  }

  const reader = new FileReader();
  reader.onload = (event) => {
    previewImg.src = event.target.result;
    previewImg.alt = file.name;
    previewImg.style.display = "block";
    placeholder.style.display = "none";
  };
  reader.readAsDataURL(file);
});

// ==========================
// MAPA
// ==========================
const map = L.map("map-container").setView([-38.4161, -63.6167], 6);

L.tileLayer("https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png", {
  attribution: "&copy; OpenStreetMap &copy; CARTO",
  subdomains: "abcd",
  maxZoom: 19
}).addTo(map);

let markerSeleccionado;

// ELIMINAR la creación de inputs ocultos - YA EXISTEN EN EL HTML
// Evento click en el mapa
map.on("click", async (e) => {
  const { lat, lng } = e.latlng;

  // Actualizar inputs visibles
  document.getElementById("latitud").value = lat.toFixed(6);
  document.getElementById("longitud").value = lng.toFixed(6);

  // Crear o mover marcador
  if (markerSeleccionado) {
    markerSeleccionado.setLatLng([lat, lng]);
  } else {
    markerSeleccionado = L.marker([lat, lng], { draggable: true }).addTo(map);

    // Evento drag del marcador
    markerSeleccionado.on("dragend", async (event) => {
      const pos = event.target.getLatLng();
      document.getElementById("latitud").value = pos.lat.toFixed(6);
      document.getElementById("longitud").value = pos.lng.toFixed(6);
      await obtenerDatosUbicacion(pos.lat, pos.lng);
    });
  }

  // Obtener y cargar datos de ubicación
  await obtenerDatosUbicacion(lat, lng);
});

// ==========================
// FUNCIÓN: Geocodificación inversa - CORREGIDA
// ==========================
async function obtenerDatosUbicacion(lat, lng) {
  try {
    const response = await fetch(
        `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}`
    );
    const data = await response.json();

    if (data && data.address) {
      const {
        road,
        house_number,
        town,
        village,
        suburb,
        city,
        municipality,
        state,
        country
      } = data.address;

      // ACTUALIZAR TODOS LOS CAMPOS DEL FORMULARIO
      document.getElementById("lugar").value = road || "";
      document.getElementById("latitud").value = lat.toFixed(6);
      document.getElementById("longitud").value = lng.toFixed(6);
      document.getElementById("altura").value = house_number || "0";
      document.getElementById("localidad").value = town || village || suburb || "-";
      document.getElementById("municipio").value = city || municipality || "-";
      document.getElementById("provincia").value = state || "-";
      document.getElementById("pais").value = country || "-";

    } else {
      console.error("No se encontró información de dirección:", data);
    }
  } catch (error) {
    console.error("Error al obtener la ubicación:", error);
  }
}

// ==========================
// FUNCIÓN: Actualizar previsualización
// ==========================
const actualizarPreview = () => {
  const titulo = document.getElementById("titulo").value || "Sin título";
  const descripcion = document.getElementById("descripcion").value || "Sin descripción";
  const categoria = document.getElementById("categoria").value;
  const lugar = document.getElementById("lugar").value;
  const fecha = document.getElementById("fecha").value;
  const coleccion = document.getElementById("coleccion").value;

  // Actualizar título y descripción
  document.getElementById("preview-title").innerText = titulo;
  document.getElementById("preview-description").innerText = `Descripción: ${descripcion}`;

  // Mostrar categoría
  const categoriasContainer = document.getElementById("preview-categorias");
  categoriasContainer.innerHTML = "";
  if (categoria && categoria !== "Selecciona una categoría") {
    const span = document.createElement("span");
    span.className = "categoria-item";
    span.textContent = categoria;
    categoriasContainer.appendChild(span);
  }

  // Mostrar colección seleccionada
  document.getElementById("preview-coleccion").innerText =
      coleccion && coleccion !== "Seleccionar colección existente"
          ? coleccion
          : "Ninguna";

  // Mostrar etiquetas con botón de eliminar
  etiquetasContainer.innerHTML = "";
  etiquetas.forEach((etq) => {
    const badge = document.createElement("span");
    badge.className = "badge bg-primary d-flex align-items-center gap-1";
    badge.style.cursor = "default";

    const text = document.createElement("span");
    text.textContent = etq;

    const btnX = document.createElement("button");
    btnX.type = "button";
    btnX.className = "btn-close btn-close-white btn-sm ms-1";
    btnX.style.filter = "invert(1)";
    btnX.addEventListener("click", () => eliminarEtiqueta(etq));

    badge.appendChild(text);
    badge.appendChild(btnX);
    etiquetasContainer.appendChild(badge);
  });

  // Extra info (lugar + fecha)
  const extraInfo = [lugar, fecha].filter(Boolean).join(" | ");
  document.getElementById("preview-extra").innerText = extraInfo;
};

// Actualización en vivo
["titulo", "descripcion", "categoria", "lugar", "fecha", "coleccion"].forEach((id) => {
  document.getElementById(id).addEventListener("input", actualizarPreview);
});

// Botón de previsualizar
document.querySelector(".btn-outline-primary")?.addEventListener("click", actualizarPreview);

// Mostrar / ocultar preview
const previewCard = document.getElementById("preview-card");
const toggleButton = document.getElementById("toggle-preview");

toggleButton.addEventListener("click", (e) => {
  e.preventDefault();
  const visible = previewCard.style.display === "block";
  previewCard.style.display = visible ? "none" : "block";
  toggleButton.textContent = visible ? "Previsualizar" : "Ocultar Previsualización";
});

// ==========================
// MANEJO DE ETIQUETAS
// ==========================
const etiquetas = [];
const inputEtiqueta = document.getElementById("etiqueta");
const btnAgregarEtiqueta = inputEtiqueta.nextElementSibling;
const etiquetasContainer = document.getElementById("preview-etiquetas");

btnAgregarEtiqueta.addEventListener("click", (e) => {
  e.preventDefault(); // evita envío del formulario
  const valor = inputEtiqueta.value.trim();
  if (valor && !etiquetas.includes(valor)) {
    etiquetas.push(valor);
    inputEtiqueta.value = "";
    actualizarPreview();
  }
});

function eliminarEtiqueta(etq) {
  const index = etiquetas.indexOf(etq);
  if (index > -1) {
    etiquetas.splice(index, 1);
    actualizarPreview();
  }
}

// Inicializar previsualización al cargar la página
document.addEventListener('DOMContentLoaded', function() {
  actualizarPreview();
});

const form = document.getElementById("formulario-hechos");


form.addEventListener("submit", (e) => {
  const titulo = document.getElementById("titulo").value.trim();
  const descripcion = document.getElementById("descripcion").value.trim();
  const categoria = document.getElementById("categoria").value;
  const latitud = document.getElementById("latitud").value.trim();
  const fecha = document.getElementById("fecha").value;

  if (!titulo || !descripcion || !categoria || categoria === "Seleccionar categoría" || !latitud || !fecha) {
    e.preventDefault(); // detiene el submit
    alert("Por favor completa todos los campos obligatorios: Título, Descripción, Categoría, Ubicación y Fecha.");
    return false;
  }
});