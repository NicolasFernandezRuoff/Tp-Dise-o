package ar.edu.utn.frba.dds.metaMapa.models.entities.filtros;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import org.springframework.data.jpa.domain.Specification;

public class FiltroProvinciaYCategoria implements IFiltroEstadistica{

    public String nombreProvincia;
    public String nombreCategoria;


    @Override
    public Specification<EstadisticasHechosProvinciaCategorias> toSpecification(){
        return Specification.<EstadisticasHechosProvinciaCategorias>
                where(nombreProvincia == null ? null : (root, q, cb) ->
                cb.equal(root.get("nombreProvincia"), nombreProvincia))
                .and(nombreCategoria == null ? null : (root, q, cb) ->
                        cb.equal(root.get("nombreCategoria"), nombreCategoria));
    }

}
