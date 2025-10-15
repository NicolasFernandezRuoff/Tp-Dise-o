package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstadisticasHechoPorProvinciaYColeccionService {

    private EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository;

    public EstadisticasHechoPorProvinciaYColeccionService(EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository,
                                                          ColeccionRepository coleccionRepository){
        this.estadisticaHechosPorProvinciaYColeccionRepository = estadisticaHechosPorProvinciaYColeccionRepository;
    }

    @Cacheable
    public List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(ColeccionInputDTO coleccion) {
        return this.estadisticaHechosPorProvinciaYColeccionRepository.findById(coleccion.getId())
                .stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList());
    }

}
