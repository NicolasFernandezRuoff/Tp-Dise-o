package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import org.springframework.data.jpa.domain.Specification;

public interface IFiltroEstadistica<T> {
    Specification<T> toSpecification();
}
