document.addEventListener("DOMContentLoaded", () => {
    const btnModificar = document.getElementById("btnSolicitarModificacion");
    const form = document.getElementById("formModificacion"); // Referencia al formulario

    // Campos de texto y sus equivalentes input/textarea/grupo de inputs
    const campos = [
        // No hay tituloTexto/tituloInput en la nueva estructura
        { texto: "categoriaTexto", input: "categoriaInput" },
        { texto: "descripcionTexto", input: "descripcionInput" },
        { texto: "ubicacionTexto", input: "ubicacionInputs" },
        // Ajustado para que apunte al ID correcto en la nueva vista
        { texto: "fechaAcontecimientoTexto", input: "fechaAcontecimientoInput" }
    ];

    let modoEdicion = false;

    // Se asume que este botón existe en la vista para iniciar la edición
    if (btnModificar) {
        btnModificar.addEventListener("click", () => {
            modoEdicion = !modoEdicion;

            campos.forEach(campo => {
                const texto = document.getElementById(campo.texto);
                const input = document.getElementById(campo.input);

                if (texto && input) { // Asegura que los elementos existen
                    if (modoEdicion) {
                        texto.classList.add("d-none");
                        input.classList.remove("d-none");
                    } else {
                        texto.classList.remove("d-none");
                        input.classList.add("d-none");
                    }
                }
            });

            // Cambiar el texto del botón según el modo
            if (modoEdicion) {
                btnModificar.innerHTML = '<i class="bi bi-check-lg me-1"></i> Enviar Solicitud';
                btnModificar.classList.remove("btn-modidificaion");
                btnModificar.classList.add("btn-modidificaion");
            } else {
                btnModificar.innerHTML = '<i class="bi bi-pencil me-1"></i> Solicitar Modificación';
                btnModificar.classList.remove("btn-modidificaion");
                btnModificar.classList.add("btn-modidificaion");

                // El formulario se envía si se desactiva el modo edición
                if (form) {
                    form.submit();
                }
            }
        });
    }
});


document.addEventListener("DOMContentLoaded", () => {
    const btnCompartir = document.getElementById("btnCompartir");

    // Lógica para copiar el enlace
    if (btnCompartir) {
        btnCompartir.addEventListener("click", async () => {
            const url = window.location.href; // obtiene la URL actual

            try {
                // Utiliza la API del portapapeles
                await navigator.clipboard.writeText(url);

                // Cambiar ícono y mostrar mensaje visual
                btnCompartir.innerHTML = '<i class="bi bi-check-lg me-1"></i> Copiado';
                // La clase btn-modidificaion se usa temporalmente para el estilo de éxito
                btnCompartir.classList.add("btn-modidificaion");
                btnCompartir.classList.remove("btn-compartir");

                // Volver al estado original después de 2 segundos
                setTimeout(() => {
                    btnCompartir.innerHTML = '<i class="bi bi-share"></i> Compartir';
                    btnCompartir.classList.remove("btn-modidificaion");
                    btnCompartir.classList.add("btn-compartir");
                }, 2000);

            } catch (err) {
                console.error("Error al copiar el enlace:", err);
                alert("No se pudo copiar el enlace. Intenta manualmente.");
            }
        });
    }
});