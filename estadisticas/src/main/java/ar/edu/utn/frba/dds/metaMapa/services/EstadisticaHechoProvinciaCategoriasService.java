package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.repositories.EstadisticaRepository;
import org.springframework.stereotype.Service;

@Service
public class EstadisticaHechoProvinciaCategoriasService
        extends AbstractEstadistica<EstadisticasHechosProvinciaCategorias> {

    public EstadisticaHechoProvinciaCategoriasService(EstadisticaRepository estadisticaRepository) {
        super(estadisticaRepository);
    }

}
