
document.addEventListener('DOMContentLoaded', () => {



    const container = document.getElementById('criterios-container');
    const criterioModalElement = document.getElementById('criterioModal');

    const criterioModal = new bootstrap.Modal(criterioModalElement);
    let criterioIndex = 0;

    const btnAddCategoria = document.getElementById('btn-add-categoria');
    const btnAddTitulo = document.getElementById('btn-add-titulo');
    const btnAddFechas = document.getElementById('btn-add-fechas');


    if (btnAddCategoria) {
        btnAddCategoria.addEventListener('click', () => {
            agregarCriterio({ tipo: 'categoria' });
            criterioModal.hide();
        });
    }

    if (btnAddTitulo) {
        btnAddTitulo.addEventListener('click', () => {
            agregarCriterio({ tipo: 'titulo' });
            criterioModal.hide();
        });
    }

    if (btnAddFechas) {
        btnAddFechas.addEventListener('click', () => {
            agregarCriterio({ tipo: 'fechas' });
            criterioModal.hide();
        });
    }


    container.addEventListener('click', (event) => {
        const removeButton = event.target.closest('.btn-remove-criterio');
        if (removeButton) {
            const criterioItem = removeButton.closest('.criterio-item');
            if (!criterioItem) return;

            criterioItem.remove();
        }
    });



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

        const categorias = typeof categoriasGlobal !== 'undefined' ? categoriasGlobal : [];
        let optionsHtml = '<option value="" >Seleccionar categoría...</option>';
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

