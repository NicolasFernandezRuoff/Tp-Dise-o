// Suponiendo que 'solicitudes' viene del backend
cargarNotificaciones();

function cargarNotificaciones() {
  const lista = document.getElementById("listaNotificacionesPendientes");
  lista.innerHTML = "";

  solicitudes.forEach(solicitud => {
    const item = crearItemNotificacion(solicitud);
    lista.appendChild(item);
  });
}

function crearItemNotificacion(solicitud) {
  const item = document.createElement("li");
  item.className = "list-group-item d-flex justify-content-between align-items-center";
  item.innerHTML = `
        <span>
            <i class="bi bi-envelope me-2 text-primary"></i>
            <strong>${solicitud.idModificacion}</strong> - ${solicitud.solicitudDehecho.titulo}
        </span>
        <i class="bi bi-chevron-right text-muted"></i>
    `;

  item.addEventListener("click", () => {
    // Marcar como activo
    document.querySelectorAll("#listaNotificacionesPendientes .active")
        .forEach(el => el.classList.remove("active"));
    item.classList.add("active");

    // Mostrar detalle
    mostrarDetalle(solicitud);
  });

  return item;
}

function mostrarDetalle(solicitud) {
  const menuTrasero = document.getElementById("menu-trasero");
  menuTrasero.style.display = "none"; // Oculta placeholder
  const contenido = document.getElementById("contenidoPrincipal");

  // Limpiar detalle previo
  contenido.querySelectorAll(".detalle-solicitud").forEach(e => e.remove());

  const detalle = document.createElement("div");
  detalle.className = "detalle-solicitud card shadow-sm mt-2";
  detalle.innerHTML = `
    <div class="card-body">
      <h3 class="card-title text-primary">Solicitud N°${solicitud.idModificacion}</h3>
      <p><strong>Hecho:</strong> ${solicitud.solicitudDehecho.titulo}</p>
      <p><strong>Motivo:</strong> ${solicitud.motivoDeEliminacion || "N/A"}</p>
      <p><strong>Contribuyente:</strong> ${solicitud.solicitudDehecho.contribuyente?.nombre || ""} ${solicitud.solicitudDehecho.contribuyente?.apellido || ""}</p>
    </div>
  `;
  contenido.appendChild(detalle);
}


