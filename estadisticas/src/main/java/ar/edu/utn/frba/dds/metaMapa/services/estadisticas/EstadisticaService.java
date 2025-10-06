package ar.edu.utn.frba.dds.metaMapa.services.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.*;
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
        System.out.println(procesadorEstadisticasHechos.getEstadisticasHechosCategorias().stream());
        estadisticaHechosPorCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosCategorias());
        estadisticaHechosPorHoraYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosHoraCategorias());
        //estadisticasSolicitudesSpamService.save(procesadorEstadisticasSolicitudes.get)
        //estadisticaHechosPorProvinciaYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciaCategorias());
        // estadisticaHechosPorProvinciaYColeccionRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciasColecciones());
    }
}
