$(document).ready(function() {
    // Inicialización de Select2 (ya presente)
    $('.select2').each(function() {
        $(this).select2({
            theme: 'bootstrap-5',
            width: '100%',
            placeholder: $(this).data('placeholder'),
            allowClear: true,
            closeOnSelect: false // Añadido para mejor usabilidad con selects múltiples
        });
    });

    // ==========================================
    // LÓGICA DE ENVÍO DE FORMULARIO (ya presente)
    // ==========================================

    const form = document.querySelector('.buscador-personalizado');

    if (form) {
        form.addEventListener('submit', function(event) {
            // Previene la sumisión normal del formulario
            event.preventDefault();

            const formData = new FormData(form);
            const finalSearchParams = new URLSearchParams();

            // Itera sobre los pares clave-valor (nombre-valor del campo)
            for (const [name, value] of formData.entries()) {
                // Solo agrega parámetros a la nueva URL si el valor NO es nulo, vacío, solo espacios o 'null'/'undefined' (Select2)
                if (value !== null && String(value).trim() !== '' && value !== 'null' && value !== 'undefined') {
                    finalSearchParams.append(name, value);
                }
            }

            // Redirigir a la URL limpia
            // form.getAttribute('action') es '/colecciones/{idColeccion}'
            window.location.href = form.getAttribute('action') + '?' + finalSearchParams.toString();
        });
    }

    // ==========================================
    // LÓGICA DE CARGA EN CASCADA (COPIA DE mapa.js)
    // ==========================================

    // Referencias a los selects (JQuery para Select2)
    const $selectProvincia = $('#filtroProvincia');
    const $selectMunicipio = $('#filtroMunicipio');
    const $selectLocalidad = $('#filtroLocalidad');

    // --- CAMBIO DE PROVINCIA ---
    $selectProvincia.on('change', function() {
        const provinciasSeleccionadas = $(this).val() || [];
        cargarMunicipios(provinciasSeleccionadas);
    });

    // --- CAMBIO DE MUNICIPIO ---
    $selectMunicipio.on('change', function() {
        const municipiosSeleccionados = $(this).val() || [];
        cargarLocalidades(municipiosSeleccionados);
    });

    // Función para cargar Municipios
    async function cargarMunicipios(provincias, preseleccionados = []) {
        $selectMunicipio.empty().trigger('change'); // Limpiar opciones anteriores y actualizar Select2

        if (provincias.length === 0) {
            $selectMunicipio.prop('disabled', true);
            return;
        }

        // Crear array de promesas (un fetch por cada provincia seleccionada)
        const promesas = provincias.map(p =>
            // NOTA: La URL /api/internal/ubicacion/municipios debe estar implementada en el backend (no está en los archivos, pero es la convención)
            fetch(`/api/internal/ubicacion/municipios?provincia=${encodeURIComponent(p)}`)
                .then(r => r.ok ? r.json() : [])
                .catch(err => [])
        );

        try {
            const resultados = await Promise.all(promesas);
            const todosLosMunicipios = resultados.flat();
            const unicos = [...new Map(todosLosMunicipios.map(item => [item.nombre, item])).values()];
            unicos.sort((a, b) => a.nombre.localeCompare(b.nombre));

            // Llenar el select
            unicos.forEach(m => {
                // Comprobamos si el municipio estaba previamente seleccionado
                const selected = preseleccionados && preseleccionados.includes(m.nombre);
                const option = new Option(m.nombre, m.nombre, selected, selected);
                $selectMunicipio.append(option);
            });

            $selectMunicipio.prop('disabled', false).trigger('change'); // Actualizar Select2 visualmente
        } catch (e) {
            console.error("Error cargando municipios", e);
        }
    }

    // Función para cargar Localidades
    async function cargarLocalidades(municipios, preseleccionados = []) {
        $selectLocalidad.empty().trigger('change');

        if (municipios.length === 0) {
            $selectLocalidad.prop('disabled', true);
            return;
        }

        const promesas = municipios.map(m =>
            fetch(`/api/internal/ubicacion/localidades?municipio=${encodeURIComponent(m)}`)
                .then(r => r.ok ? r.json() : [])
                .catch(err => [])
        );

        try {
            const resultados = await Promise.all(promesas);
            const todasLasLocalidades = resultados.flat();
            const unicas = [...new Map(todasLasLocalidades.map(item => [item.nombre, item])).values()];
            unicas.sort((a, b) => a.nombre.localeCompare(b.nombre));

            unicas.forEach(l => {
                const selected = preseleccionados && preseleccionados.includes(l.nombre);
                const option = new Option(l.nombre, l.nombre, selected, selected);
                $selectLocalidad.append(option);
            });

            $selectLocalidad.prop('disabled', false).trigger('change');
        } catch (e) {
            console.error("Error cargando localidades", e);
        }
    }

    // ==========================================
    // RESTAURACIÓN DE ESTADO (AL RECARGAR)
    // ==========================================
    // NOTA: 'preSelectedMunicipios' y 'preSelectedLocalidades' vienen del script inyectado en coleccion.html
    if (typeof preSelectedMunicipios !== 'undefined' && preSelectedMunicipios !== null && preSelectedMunicipios.length > 0) {
        const provs = $selectProvincia.val();

        if(provs && provs.length > 0) {
            cargarMunicipios(provs, preSelectedMunicipios).then(() => {
                if (typeof preSelectedLocalidades !== 'undefined' && preSelectedLocalidades !== null && preSelectedLocalidades.length > 0) {
                    // Carga las localidades de los municipios *pre-seleccionados*
                    cargarLocalidades(preSelectedMunicipios, preSelectedLocalidades);
                }
            });
        }
    }

});