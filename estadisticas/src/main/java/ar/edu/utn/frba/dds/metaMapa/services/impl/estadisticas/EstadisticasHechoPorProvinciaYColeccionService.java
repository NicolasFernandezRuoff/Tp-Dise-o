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

    @Cacheable("EstadisticasPorProvColec")
    public List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(ColeccionInputDTO coleccion) {
        try {
            if (coleccion == null || coleccion.getId() == null) {
                return this.estadisticaHechosPorProvinciaYColeccionRepository.findAll()
                        .stream()
                        .map(EstadisticaMapper::toDTO)
                        .collect(Collectors.toList());
            }
            System.out.println("[EstadisticasHechoPorProvinciaYColeccionService] Obteniendo estadísticas para colección: " + coleccion.getId());
            var estadisticas = this.estadisticaHechosPorProvinciaYColeccionRepository.findAll();
            System.out.println("[EstadisticasHechoPorProvinciaYColeccionService] Total estadísticas en BD: " + estadisticas.size());
            
            // Filtrar por colección si se especifica un ID
            if (coleccion.getId() != null) {
                estadisticas = estadisticas.stream()
                        .filter(est -> est.getColeccion() != null && est.getColeccion().getId().equals(coleccion.getId()))
                        .collect(Collectors.toList());
                System.out.println("[EstadisticasHechoPorProvinciaYColeccionService] Estadísticas filtradas por colección " + coleccion.getId() + ": " + estadisticas.size());
            }
            
            return estadisticas.stream()
                    .map(estadistica -> {
                        try {
                            return EstadisticaMapper.toDTO(estadistica);
                        } catch (Exception e) {
                            System.err.println("[EstadisticasHechoPorProvinciaYColeccionService] Error mapeando estadística: " + e.getMessage());
                            e.printStackTrace();
                            return null;
                        }
                    })
                    .filter(dto -> dto != null)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("[EstadisticasHechoPorProvinciaYColeccionService] Error general: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

}
