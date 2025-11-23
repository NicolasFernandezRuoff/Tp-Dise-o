// ==========================
// CONFIGURACIÓN INICIAL Y VARIABLES
// ==========================
const fileInput = document.getElementById("fileUpload");
const previewImg = document.getElementById("preview-img");
const placeholder = document.getElementById("preview-placeholder");

// Selectores de Ubicación
const selectProvincia = document.getElementById("selectProvincia");
const selectMunicipio = document.getElementById("selectMunicipio");
const selectLocalidad = document.getElementById("selectLocalidad");

// Inputs de coordenadas
const inputLatitud = document.getElementById("latitud");
const inputLongitud = document.getElementById("longitud");

// ==========================
// MANEJO DE IMAGEN PREVIEW
// ==========================
fileInput.addEventListener("change", (e) => {
  const file = e.target.files[0];
  if (!file) {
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
// MAPA (LEAFLET)
// ==========================
const map = L.map("map-container").setView([-38.4161, -63.6167], 5); // Vista inicial Argentina

L.tileLayer("https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png", {
  attribution: "&copy; OpenStreetMap &copy; CARTO",
  subdomains: "abcd",
  maxZoom: 19
}).addTo(map);

let markerSeleccionado;

// Evento: Click en el mapa
map.on("click", async (e) => {
  const { lat, lng } = e.latlng;
  actualizarMarcador(lat, lng);
  await obtenerDatosUbicacionInversa(lat, lng);
});

function actualizarMarcador(lat, lng) {
  inputLatitud.value = lat.toFixed(6);
  inputLongitud.value = lng.toFixed(6);

  if (markerSeleccionado) {
    markerSeleccionado.setLatLng([lat, lng]);
  } else {
    markerSeleccionado = L.marker([lat, lng], { draggable: true }).addTo(map);
    markerSeleccionado.on("dragend", async (event) => {
      const pos = event.target.getLatLng();
      inputLatitud.value = pos.lat.toFixed(6);
      inputLongitud.value = pos.lng.toFixed(6);
      await obtenerDatosUbicacionInversa(pos.lat, pos.lng);
    });
  }
  map.setView([lat, lng], map.getZoom()); // Centrar mapa
}

// ==========================
// LÓGICA DE UBICACIÓN (CASCADA Y GEOCODING)
// ==========================
// 1. Cargar Municipios al cambiar Provincia
selectProvincia.addEventListener("change", async () => {
  const provincia = selectProvincia.value;

  // Resetear selects hijos
  selectMunicipio.innerHTML = '<option selected disabled value="">Cargando...</option>';
  selectMunicipio.disabled = true;
  selectLocalidad.innerHTML = '<option selected disabled value="">Seleccionar...</option>';
  selectLocalidad.disabled = true;

  if (provincia) {
    try {
      // CORRECCIÓN: Apuntar al controlador interno del Frontend
      const response = await fetch(`/api/internal/ubicacion/municipios?provincia=${encodeURIComponent(provincia)}`);

      if (response.ok) {
        const municipios = await response.json(); // Esperamos List<MunicipioDTO>

        selectMunicipio.innerHTML = '<option selected disabled value="">Seleccionar Municipio</option>';

        if (municipios.length === 0) {
          selectMunicipio.innerHTML = '<option disabled>No hay municipios</option>';
        }

        municipios.forEach(m => {
          const option = document.createElement("option");
          option.value = m.nombre; // Asegúrate que tu DTO tiene 'nombre'
          option.text = m.nombre;
          selectMunicipio.appendChild(option);
        });
        selectMunicipio.disabled = false;
      } else {
        console.error("Error del servidor:", response.status);
        selectMunicipio.innerHTML = '<option selected disabled value="">Error al cargar</option>';
      }
    } catch (error) {
      console.error("Error cargando municipios:", error);
      selectMunicipio.innerHTML = '<option selected disabled value="">Error de conexión</option>';
    }
  }
});

// 2. Cargar Localidades al cambiar Municipio
selectMunicipio.addEventListener("change", async () => {
  const municipio = selectMunicipio.value;
  // const provincia = selectProvincia.value; // No se usa para el fetch, pero sí para el mapa

  selectLocalidad.innerHTML = '<option selected disabled value="">Cargando...</option>';
  selectLocalidad.disabled = true;

  if (municipio) {
    try {
      // CORRECCIÓN: Apuntar al controlador interno
      const response = await fetch(`/api/internal/ubicacion/localidades?municipio=${encodeURIComponent(municipio)}`);

      if (response.ok) {
        const localidades = await response.json();

        selectLocalidad.innerHTML = '<option selected disabled value="">Seleccionar Localidad</option>';

        if (localidades.length === 0) {
          selectLocalidad.innerHTML = '<option disabled>No hay localidades</option>';
        }

        localidades.forEach(l => {
          const option = document.createElement("option");
          option.value = l.nombre;
          option.text = l.nombre;
          selectLocalidad.appendChild(option);
        });
        selectLocalidad.disabled = false;

        // Centrar mapa en el municipio
        const prov = selectProvincia.value;
        buscarCoordenadasPorNombre(`${municipio}, ${prov}, Argentina`);
      }
    } catch (error) {
      console.error("Error cargando localidades:", error);
      selectLocalidad.innerHTML = '<option selected disabled value="">Error al cargar</option>';
    }
  }
});

selectLocalidad.addEventListener("change", () => {
  const loc = selectLocalidad.value;
  const mun = selectMunicipio.value;
  const prov = selectProvincia.value;
  if(loc) {
    buscarCoordenadasPorNombre(`${loc}, ${mun}, ${prov}, Argentina`);
    actualizarPreview();
  }
});

// Función para mover el mapa cuando seleccionan los combos
async function buscarCoordenadasPorNombre(query) {
  try {
    const response = await fetch(`https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(query)}&limit=1`);
    const data = await response.json();
    if (data && data.length > 0) {
      const { lat, lon } = data[0];
      const latNum = parseFloat(lat);
      const lngNum = parseFloat(lon);
      actualizarMarcador(latNum, lngNum);
    }
  } catch (e) {
    console.error("No se pudo centrar el mapa:", e);
  }
}

// ==========================
// GEOCODIFICACIÓN INVERSA (DEL MAPA A LOS SELECTS)
// ==========================
async function obtenerDatosUbicacionInversa(lat, lng) {
  try {
    const response = await fetch(
        `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}`
    );
    const data = await response.json();

    if (data && data.address) {
      const { state, city, municipality, town, village, suburb } = data.address;

      // Intentar matchear con los selects (Esto es "best effort" porque los nombres pueden variar)
      const provinciaDetectada = state;
      const municipioDetectado = city || municipality || town; // Nominatim varía mucho aquí

      // Seleccionar Provincia
      if (provinciaDetectada) {
        setSelectValue(selectProvincia, provinciaDetectada);
        // Disparar evento change manualmente para cargar municipios
        selectProvincia.dispatchEvent(new Event('change'));

        // Esperar un poco a que carguen los municipios (chapuza necesaria por async)
        setTimeout(() => {
          if (municipioDetectado) {
            setSelectValue(selectMunicipio, municipioDetectado);
            selectMunicipio.dispatchEvent(new Event('change'));
          }
        }, 1000);
      }
    }
  } catch (error) {
    console.error("Error al obtener la ubicación:", error);
  }
  actualizarPreview();
}

// Helper para seleccionar opción por texto aproximado
function setSelectValue(select, textToFind) {
  for (let i = 0; i < select.options.length; i++) {
    if (select.options[i].text.toLowerCase().includes(textToFind.toLowerCase())) {
      select.selectedIndex = i;
      return;
    }
  }
}


// ==========================
// ACTUALIZAR PREVIEW
// ==========================
const actualizarPreview = () => {
  const titulo = document.getElementById("titulo").value || "Sin título";
  const descripcion = document.getElementById("descripcion").value || "Sin descripción";
  const categoria = document.getElementById("categoria").value;
  const fechaInput = document.getElementById("fecha").value;
  // const coleccion = document.getElementById("coleccion").value; // ELIMINADO

  // Ubicación compuesta
  const loc = selectLocalidad.value && selectLocalidad.value !== "Seleccionar Localidad" ? selectLocalidad.value : "";
  const prov = selectProvincia.value && selectProvincia.value !== "Seleccionar Provincia" ? selectProvincia.value : "";
  const ubicacionTexto = loc ? `${loc}, ${prov}` : prov || "Ubicación desconocida";

  // Formateo de Fecha
  let fechaFormateada = "Fecha desconocida";
  if (fechaInput) {
    const date = new Date(fechaInput);
    fechaFormateada = date.toLocaleDateString('es-AR', { year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit' });
  }

  // Actualizar DOM Preview
  document.getElementById("preview-title").innerText = titulo;
  document.getElementById("preview-description").innerText = `Descripción: ${descripcion}`;

  // Categoría
  const catContainer = document.getElementById("preview-categorias");
  catContainer.innerHTML = "";
  if (categoria && categoria !== "Seleccionar categoría") {
    const span = document.createElement("span");
    span.className = "categoria-item";
    span.textContent = categoria;
    catContainer.appendChild(span);
  }

  // Extra Info
  document.getElementById("preview-extra").innerText = `${ubicacionTexto} | ${fechaFormateada}`;

  // Etiquetas
  etiquetasContainer.innerHTML = "";
  etiquetas.forEach((etq) => {
    const badge = document.createElement("span");
    badge.className = "badge bg-primary d-flex align-items-center gap-1";
    const text = document.createElement("span");
    text.textContent = etq;
    const btnX = document.createElement("button");
    btnX.type = "button";
    btnX.className = "btn-close btn-close-white btn-sm ms-1";
    btnX.onclick = () => eliminarEtiqueta(etq);
    badge.appendChild(text);
    badge.appendChild(btnX);
    etiquetasContainer.appendChild(badge);
  });
};

// Listeners para Preview (Sin colección)
["titulo", "descripcion", "categoria", "fecha"].forEach((id) => {
  const el = document.getElementById(id);
  if(el) el.addEventListener("input", actualizarPreview);
});

// Botón Toggle Preview
const previewCard = document.getElementById("preview-card");
const toggleButton = document.getElementById("toggle-preview");
if(toggleButton){
  toggleButton.addEventListener("click", (e) => {
    e.preventDefault();
    const visible = previewCard.style.display === "block";
    previewCard.style.display = visible ? "none" : "block";
    toggleButton.textContent = visible ? "Previsualizar" : "Ocultar Previsualización";
  });
}

// ==========================
// ETIQUETAS
// ==========================
const etiquetas = [];
const inputEtiqueta = document.getElementById("etiqueta");
const btnAgregarEtiqueta = document.getElementById("btnAgregarEtiqueta"); // Usar ID mejor
const etiquetasContainer = document.getElementById("preview-etiquetas");

if(btnAgregarEtiqueta){
  btnAgregarEtiqueta.addEventListener("click", (e) => {
    e.preventDefault();
    const valor = inputEtiqueta.value.trim();
    if (valor && !etiquetas.includes(valor)) {
      etiquetas.push(valor);
      inputEtiqueta.value = "";
      actualizarPreview();
    }
  });
}

function eliminarEtiqueta(etq) {
  const index = etiquetas.indexOf(etq);
  if (index > -1) {
    etiquetas.splice(index, 1);
    actualizarPreview();
  }
}

// ==========================
// VALIDACIÓN FINAL AL SUBMIT
// ==========================
document.getElementById("formulario-hechos").addEventListener("submit", (e) => {
  const titulo = document.getElementById("titulo");
  const descripcion = document.getElementById("descripcion");
  const categoria = document.getElementById("categoria");
  const prov = selectProvincia;
  const lat = inputLatitud;

  let valido = true;

  // Función helper para marcar errores
  const marcar = (input, condicion) => {
    if (condicion) {
      input.classList.add("is-invalid");
      valido = false;
    } else {
      input.classList.remove("is-invalid");
    }
  };

  marcar(titulo, titulo.value.trim() === "");
  marcar(descripcion, descripcion.value.trim() === "");
  marcar(categoria, categoria.value === "");
  marcar(prov, prov.value === "" || prov.value === "Seleccionar Provincia");
  marcar(lat, lat.value.trim() === "");

  if (!valido) {
    e.preventDefault();
    alert("Por favor completa todos los campos obligatorios antes de enviar.");
    return false;
  }
});

// Inicializar al cargar
document.addEventListener('DOMContentLoaded', () => {
  actualizarPreview();
});

document.getElementById("fileUpload").addEventListener("change", function(event) {
  const message = document.getElementById("previewMessage");
  const total = event.target.files.length;

  if (total > 0) {
    message.textContent = total === 1
        ? "Imagen cargada ✔️ "
        : total + " imágenes cargadas ✔️";
  } else {
    message.textContent = "";
  }
});