package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import io.sentry.Sentry;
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

    @Cacheable("EstadisticasPorProvColec")
    public List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(Long coleccion) {
        try {
            List<EstadisticasHechosProvinciasColecciones> estadisticas;

            if (coleccion == null) {
                estadisticas = this.estadisticaHechosPorProvinciaYColeccionRepository.findLastByColeccionId(1L);
            }

            // Caso 2: Con filtro de Colección
            else {
                estadisticas = this.estadisticaHechosPorProvinciaYColeccionRepository.findLastByColeccionId(coleccion);
            }

            // El mapeo se realiza solo sobre los resultados ya filtrados por la BD
            return estadisticas.stream()
                    .map(EstadisticaMapper::toDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            Sentry.captureException(e);
            System.err.println("[EstadisticasHechoPorProvinciaYColeccionService] Error general: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

}
