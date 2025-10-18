document.addEventListener("DOMContentLoaded", () => {
    const btnModificar = document.getElementById("btnSolicitarModificacion");
    const form = document.getElementById("formModificacion");

    // Campos de texto y sus equivalentes input/textarea
    const campos = [
        { texto: "tituloTexto", input: "tituloInput" },
        { texto: "categoriaTexto", input: "categoriaInput" },
        { texto: "descripcionTexto", input: "descripcionInput" },
        { texto: "ubicacionTexto", input: "ubicacionInputs" },
        { texto: "fechaTexto", input: "fechaInput" }
    ];

    let modoEdicion = false;

    btnModificar.addEventListener("click", () => {
        modoEdicion = !modoEdicion;

        campos.forEach(campo => {
            const texto = document.getElementById(campo.texto);
            const input = document.getElementById(campo.input);

            if (modoEdicion) {
                texto.classList.add("d-none");
                input.classList.remove("d-none");
            } else {
                texto.classList.remove("d-none");
                input.classList.add("d-none");
            }
        });

        // Cambiar el texto del botón según el modo
        if (modoEdicion) {
            btnModificar.innerHTML = '<i class="bi bi-check-lg"></i> Enviar Solicitud';
            btnModificar.classList.remove("btn-modidificaion");
            btnModificar.classList.add("btn-modidificaion");
        } else {
            btnModificar.innerHTML = '<i class="bi bi-pencil"></i> Solicitar Modificación';
            btnModificar.classList.remove("btn-modidificaion");
            btnModificar.classList.add("btn-modidificaion");

            form.submit();
        }
    });
});


document.addEventListener("DOMContentLoaded", () => {
    const btnCompartir = document.getElementById("btnCompartir");

    btnCompartir.addEventListener("click", async () => {
        const url = window.location.href; // obtiene la URL actual

        try {
            await navigator.clipboard.writeText(url);

            // Cambiar ícono y mostrar mensaje visual
            btnCompartir.innerHTML = '<i class="bi bi-check-lg"></i> Copiado';
            btnCompartir.classList.add("btn-modidificaion");

            // Volver al estado original después de 2 segundos
            setTimeout(() => {
                btnCompartir.innerHTML = '<i class="bi bi-share"></i> Compartir';
                btnCompartir.classList.remove("btn-modidificaion");
            }, 2000);

        } catch (err) {
            console.error("Error al copiar el enlace:", err);
            alert("No se pudo copiar el enlace. Intenta manualmente.");
        }
    });
});