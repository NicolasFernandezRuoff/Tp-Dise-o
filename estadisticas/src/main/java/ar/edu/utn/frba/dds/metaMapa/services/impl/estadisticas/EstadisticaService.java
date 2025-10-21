package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.*;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadisticaService implements IEstadisticaService {
    @Autowired
    private EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorProvinciaYCategoriaRepository estadisticaHechosPorProvinciaYCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository;

    @Autowired
    private EstadisticaSolicitudesSpamRepository estadisticasSolicitudesSpamService;

    public void actualizarEstadisticas(ProcesadorEstadisticasHechos procesadorEstadisticasHechos,
                                       ProcesadorEstadisticasSolicitudes procesadorEstadisticasSolicitudes) {
        System.out.println(" [EstadisticaService] Iniciando actualización de estadísticas en base de datos...");
        
        try {
            var estadisticasCategorias = procesadorEstadisticasHechos.getEstadisticasHechosCategorias();
            System.out.println(" [EstadisticaService] Guardando estadísticas por categoría: " + (estadisticasCategorias != null ? estadisticasCategorias.size() : 0));
            estadisticaHechosPorCategoriaRepository.saveAll(estadisticasCategorias);
            
            var estadisticasHoraCategoria = procesadorEstadisticasHechos.getEstadisticasHechosHoraCategorias();
            System.out.println(" [EstadisticaService] Guardando estadísticas por hora y categoría: " + (estadisticasHoraCategoria != null ? estadisticasHoraCategoria.size() : 0));
            estadisticaHechosPorHoraYCategoriaRepository.saveAll(estadisticasHoraCategoria);
            
            System.out.println("[EstadisticaService] Guardando estadística de spam...");
            estadisticasSolicitudesSpamService.save(procesadorEstadisticasSolicitudes.getEstadisticaSpam());
            
            var estadisticasProvinciaCategoria = procesadorEstadisticasHechos.getEstadisticasHechosProvinciaCategorias();
            System.out.println(" [EstadisticaService] Guardando estadísticas por provincia y categoría: " + (estadisticasProvinciaCategoria != null ? estadisticasProvinciaCategoria.size() : 0));
            estadisticaHechosPorProvinciaYCategoriaRepository.saveAll(estadisticasProvinciaCategoria);
            
            var estadisticasProvinciaColeccion = procesadorEstadisticasHechos.getEstadisticasHechosProvinciasColecciones();
            System.out.println(" [EstadisticaService] Guardando estadísticas por provincia y colección: " + (estadisticasProvinciaColeccion != null ? estadisticasProvinciaColeccion.size() : 0));
            estadisticaHechosPorProvinciaYColeccionRepository.saveAll(estadisticasProvinciaColeccion);
            
            System.out.println(" [EstadisticaService] Estadísticas actualizadas exitosamente en base de datos");
        } catch (Exception e) {
            System.out.println(" [EstadisticaService] Error al actualizar estadísticas: " + e.getMessage());
            throw e;
        }
    }
}
