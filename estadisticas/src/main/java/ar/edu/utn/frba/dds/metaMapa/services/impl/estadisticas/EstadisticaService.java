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
        estadisticaHechosPorCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosCategorias());
        estadisticaHechosPorHoraYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosHoraCategorias());
        estadisticasSolicitudesSpamService.save(procesadorEstadisticasSolicitudes.getEstadisticaSpam());
        estadisticaHechosPorProvinciaYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciaCategorias());
        estadisticaHechosPorProvinciaYColeccionRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciasColecciones());
    }
}
