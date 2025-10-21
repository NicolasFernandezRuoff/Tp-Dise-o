package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import org.springframework.data.jpa.domain.Specification;

public class FiltroPorCategoria implements IFiltroEstadistica{

    private final String nombreCategoria;

    public FiltroPorCategoria(String nombreCategoria){
        this.nombreCategoria = nombreCategoria;
    }

    @Override
    public Specification<EstadisticasHechosCategorias> toSpecification() {
        return Specification.<EstadisticasHechosCategorias>
                where((nombreCategoria == null) ? null
                : (root, q, cb) -> cb.equal(root.get("categoria").get("nombre"), nombreCategoria));
    }

}
