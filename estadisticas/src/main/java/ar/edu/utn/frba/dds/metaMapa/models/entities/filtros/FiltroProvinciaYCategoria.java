package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class FiltroProvinciaYCategoria implements IFiltroEstadistica {

    private final List<String> nombresProvincias;
    private final List<String> nombresCategorias;

    public FiltroProvinciaYCategoria(List<String> nombresProvincias, List<String> nombresCategorias) {
        this.nombresProvincias = nombresProvincias;
        this.nombresCategorias = nombresCategorias;
    }

    @Override
    public Specification<EstadisticasHechosProvinciaCategorias> toSpecification() {
        return Specification.<EstadisticasHechosProvinciaCategorias>
                        where((nombresProvincias == null || nombresProvincias.isEmpty()) ? null
                        : (root, q, cb) -> root.get("nombreProvincia").in(nombresProvincias))
                        .and((nombresCategorias == null || nombresCategorias.isEmpty()) ? null
                                : (root, q, cb) -> root.get("nombreCategoria").in(nombresCategorias));
    }
}