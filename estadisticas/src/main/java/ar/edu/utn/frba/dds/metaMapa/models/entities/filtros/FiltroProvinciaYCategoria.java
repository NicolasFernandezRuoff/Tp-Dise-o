package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class FiltroProvinciaYCategoria implements IFiltroEstadistica {

    //private final List<String> nombresProvincias;
    private final List<String> nombresCategorias;

    public FiltroProvinciaYCategoria(List<String> nombresCategorias) {
        // this.nombresProvincias = nombresProvincias;
        this.nombresCategorias = nombresCategorias;
    }

    @Override
    public Specification<EstadisticasHechosProvinciaCategorias> toSpecification() {
        return Specification.<EstadisticasHechosProvinciaCategorias>
                        where((nombresCategorias == null || nombresCategorias.isEmpty()) ? null
                        : (root, q, cb) -> root.get("categoria").get("nombre").in(nombresCategorias));
    }
}