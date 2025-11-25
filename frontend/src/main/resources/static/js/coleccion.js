$(document).ready(function() {
    $('.select2').each(function() {
        $(this).select2({
            theme: 'bootstrap-5',
            width: '100%',
            placeholder: $(this).data('placeholder'),
            allowClear: true
        });
    });

    const form = document.querySelector('.buscador-personalizado');

    if (form) {
        form.addEventListener('submit', function(event) {
            // Previene la sumisión normal del formulario
            event.preventDefault();

            const formData = new FormData(form);
            const finalSearchParams = new URLSearchParams();

            // Itera sobre los pares clave-valor (nombre-valor del campo)
            for (const [name, value] of formData.entries()) {
                // Solo agrega parámetros a la nueva URL si el valor NO es nulo, vacío o solo espacios.
                // Esto limpia la URL de `titulos=` o `fechaInicio=`.
                if (value !== null && String(value).trim() !== '') {
                    finalSearchParams.append(name, value);
                }
            }

            // Redirigir a la URL limpia
            // form.getAttribute('action') es '/colecciones/{idColeccion}'
            window.location.href = form.getAttribute('action') + '?' + finalSearchParams.toString();
        });
    }
});