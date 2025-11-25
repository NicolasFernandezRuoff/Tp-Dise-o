document.addEventListener("DOMContentLoaded", function () {

    $('.select2').select2({
        theme: "bootstrap-5",
        width: '100%',
        placeholder: function() { return $(this).data('placeholder'); },
        closeOnSelect: false, // Mantiene el desplegable abierto para elegir varios
        allowClear: false     // DESACTIVADO: Evita que la X grande borre todo accidentalmente
    });

    // Referencias a los selects (JQuery para Select2)
    const $selectColeccion = $('#idColeccion');
    const $selectProvincia = $('#filtroProvincia');
    const $selectMunicipio = $('#filtroMunicipio');
    const $selectLocalidad = $('#filtroLocalidad');

    // Referencia al botón
    const $btnAplicarFiltros = $('#btnAplicarFiltros'); // <-- Nueva referencia

    // Función para habilitar/deshabilitar el botón
    function toggleAplicarFiltrosButton() {
        // Obtenemos el valor de la colección.
        // Si es una cadena vacía (opción por defecto) o null, significa que no se ha elegido una colección.
        const idColeccionSeleccionada = $selectColeccion.val();

        const isColeccionSelected = idColeccionSeleccionada !== null && idColeccionSeleccionada !== '';

        $btnAplicarFiltros.prop('disabled', !isColeccionSelected);
    }

    // ==========================================
    // LÓGICA DE CONTROL DEL BOTÓN DE FILTROS
    // ==========================================

    // 1. Establecer el estado inicial del botón al cargar la página
    toggleAplicarFiltrosButton();

    // 2. Escuchar el cambio en el select de Colección
    $selectColeccion.on('change', toggleAplicarFiltrosButton);


    // ==========================================
    // LÓGICA DE CARGA EN CASCADA
    // ==========================================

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
        $selectMunicipio.empty(); // Limpiar opciones anteriores

        if (provincias.length === 0) {
            $selectMunicipio.prop('disabled', true);
            return;
        }

        // Crear array de promesas (un fetch por cada provincia seleccionada)
        const promesas = provincias.map(p =>
            fetch(`/api/internal/ubicacion/municipios?provincia=${encodeURIComponent(p)}`)
                .then(r => r.ok ? r.json() : [])
                .catch(err => [])
        );

        try {
            const resultados = await Promise.all(promesas);
            // Aplanar resultados (array de arrays -> un solo array gigante)
            const todosLosMunicipios = resultados.flat();

            // Eliminar duplicados por nombre (usando un Map)
            const unicos = [...new Map(todosLosMunicipios.map(item => [item.nombre, item])).values()];

            // Ordenar alfabéticamente
            unicos.sort((a, b) => a.nombre.localeCompare(b.nombre));

            // Llenar el select
            unicos.forEach(m => {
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
        $selectLocalidad.empty();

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
    if (typeof preSelectedMunicipios !== 'undefined' && preSelectedMunicipios !== null) {
        const provs = $selectProvincia.val();

        if(provs && provs.length > 0) {
            // Si hay provincias seleccionadas al cargar, disparamos la carga de municipios
            // y le pasamos qué municipios deben marcarse como "selected"
            cargarMunicipios(provs, preSelectedMunicipios).then(() => {
                // Una vez cargados los municipios, si había localidades seleccionadas, las cargamos
                if (typeof preSelectedLocalidades !== 'undefined' && preSelectedLocalidades !== null && preSelectedLocalidades.length > 0) {
                    // Ojo: necesitamos los municipios YA seleccionados en el DOM,
                    // pero como acabamos de inyectarlos, leemos preSelectedMunicipios directo
                    cargarLocalidades(preSelectedMunicipios, preSelectedLocalidades);
                }
            });
        }
    }
    // ==========================================
    //  MANEJO DE ENVÍO DE FORMULARIO PARA LIMPIAR PARÁMETROS VACÍOS
    // ==========================================

    const $form = $('.buscador-personalizado');

    $form.on('submit', function(event) {
        event.preventDefault(); // Detener el envío normal del formulario
        const formData = new FormData(this);
        const url = new URL(this.action);

        url.search = ''; // Limpiar cualquier parámetro de la URL base

        // Iterar sobre los pares clave-valor de los datos del formulario
        for (const [key, value] of formData.entries()) {
            // Eliminar valores que sean nulos, vacíos o que Select2 crea como valores no seleccionados
            if (value !== null && value !== '' && value !== 'null' && value !== 'undefined') {
                url.searchParams.append(key, value);
            }
        }

        // Redirigir a la URL limpia
        window.location.href = url.toString();
    });
    // ==========================================

});