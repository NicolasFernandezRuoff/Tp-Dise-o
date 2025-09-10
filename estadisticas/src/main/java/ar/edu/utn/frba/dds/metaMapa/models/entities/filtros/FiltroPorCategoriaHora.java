package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import org.springframework.data.jpa.domain.Specification;

public class FiltroPorCategoriaHora implements IFiltroEstadistica{

    private final String nombreCategoria;

    public FiltroPorCategoriaHora(String nombreCategoria){
        this.nombreCategoria = nombreCategoria;
    }

    @Override
    public Specification<EstadisticasHechosHoraCategorias> toSpecification() {
        return Specification.<EstadisticasHechosHoraCategorias>
                where((nombreCategoria == null) ? null
                : (root, q, cb) -> root.get("nombreCategoria").in(nombreCategoria));
    }
}
