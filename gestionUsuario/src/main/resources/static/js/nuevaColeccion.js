document.addEventListener('DOMContentLoaded', () => {

    // --- INICIALIZACIÓN ---
    const container = document.getElementById('criterios-container');
    const criterioModalElement = document.getElementById('criterioModal');
    // Asegurarse que bootstrap está cargado
    if (typeof bootstrap === 'undefined') {
        console.error('Bootstrap no está cargado. Asegúrate de que el script de Bootstrap esté incluido antes que este.');
        return;
    }
    const criterioModal = new bootstrap.Modal(criterioModalElement);
    let criterioIndex = 0;

    const btnAddCategoria = document.getElementById('btn-add-categoria');
    const btnAddTitulo = document.getElementById('btn-add-titulo');
    const btnAddFechas = document.getElementById('btn-add-fechas');

    // --- LÓGICA DE EVENTOS ---

    // 1. Listeners para los botones de agregar en el modal
    btnAddCategoria.addEventListener('click', () => {
        agregarCriterio({ tipo: 'categoria' });
        btnAddCategoria.disabled = true;
        criterioModal.hide();
    });

    btnAddTitulo.addEventListener('click', () => {
        agregarCriterio({ tipo: 'titulo' });
        btnAddTitulo.disabled = true;
        criterioModal.hide();
    });

    btnAddFechas.addEventListener('click', () => {
        agregarCriterio({ tipo: 'fechas' });
        btnAddFechas.disabled = true;
        criterioModal.hide();
    });

    // 2. Listener para el botón de eliminar
    container.addEventListener('click', (event) => {
        const removeButton = event.target.closest('.btn-remove-criterio');
        if (removeButton) {
            const criterioItem = removeButton.closest('.criterio-item');
            const fieldType = criterioItem.dataset.fieldType;

            // Reactivar el botón correspondiente
            switch (fieldType) {
                case 'categoria':
                    btnAddCategoria.disabled = false;
                    break;
                case 'titulo':
                    btnAddTitulo.disabled = false;
                    break;
                case 'fechas':
                    btnAddFechas.disabled = false;
                    break;
            }
            criterioItem.remove();
        }
    });

    // --- FUNCIONES AUXILIARES ---

    function agregarCriterio(opciones) {
        const div = document.createElement('div');
        div.className = 'criterio-item';
        div.dataset.fieldType = opciones.tipo;
        div.innerHTML = generarPlantillaCriterio(criterioIndex, opciones);
        container.appendChild(div);
        criterioIndex++;
    }

    function generarPlantillaCriterio(index, opciones) {
        const nombreBase = `criterioDePertenencia[${index}]`;
        let fieldsHtml = '';
        let badgeText = '';

        // Usamos la variable global definida en el HTML
        const categorias = typeof categoriasGlobal !== 'undefined' ? categoriasGlobal : [];
        let optionsHtml = '<option value="" disabled selected>Seleccionar categoría...</option>';
        categorias.forEach(cat => {
            optionsHtml += `<option value="${cat.categoria}">${cat.categoria}</option>`;
        });

        switch (opciones.tipo) {
            case 'categoria':
                badgeText = 'Categoría';
                fieldsHtml = `
                    <div class="col-12 mb-3">
                        <label class="form-label fw-semibold"><i class="bi bi-tags"></i> Categoría</label>
                        <select name="${nombreBase}.categoria" class="form-select shadow-sm rounded-3" required>
                            ${optionsHtml}
                        </select>
                    </div>`;
                break;
            case 'titulo':
                badgeText = 'Título';
                fieldsHtml = `
                    <div class="col-12 mb-3">
                        <label class="form-label">Título</label>
                        <input type="text" name="${nombreBase}.titulo" class="form-control" placeholder="Ej: Temperatura" required>
                    </div>`;
                break;
            case 'fechas':
                badgeText = 'Rango de Fechas';
                fieldsHtml = `
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Fecha inicio</label>
                        <input type="date" name="${nombreBase}.fechaInicio" class="form-control" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Fecha fin</label>
                        <input type="date" name="${nombreBase}.fechaFin" class="form-control" required>
                    </div>`;
                break;
        }

        return `
            <button type="button" class="btn-close btn-remove-criterio" aria-label="Eliminar criterio"></button>
            <h6 class="text-secondary mb-3">Criterio por <span class="badge bg-primary fw-normal text-capitalize">${badgeText}</span></h6>
            <div class="row">
                ${fieldsHtml}
            </div>
        `;
    }
});
