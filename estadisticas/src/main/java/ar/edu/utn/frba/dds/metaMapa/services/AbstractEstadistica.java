package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.IFiltroEstadistica;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

// Clase abstracta que sirve para cualquier service de estadistica
public abstract class AbstractEstadistica<T> {

    // Permite crear Specification (filtros) de manera dinamica y combinables
    private final JpaSpecificationExecutor<T> repository;

    protected AbstractEstadistica(JpaSpecificationExecutor<T> repository) {
        this.repository = repository;
    }

    // Le pasamos el filtro especifico que sería el DTO que recibimos y se mapea a un specification
    public List<T> buscar(IFiltroEstadistica<T> filtro) {
        Specification<T> spec = filtro == null ? null : filtro.toSpecification();
        // busca en el repositorio de la estadistica concreta
        return repository.findAll(spec);
    }
}
