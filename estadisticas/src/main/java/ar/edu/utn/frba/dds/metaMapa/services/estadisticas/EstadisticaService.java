package ar.edu.utn.frba.dds.metaMapa.services.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorHoraYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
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

    public void actualizarEstadisticas(ProcesadorEstadisticasHechos procesadorEstadisticasHechos) {
        estadisticaHechosPorCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosCategorias());
        estadisticaHechosPorHoraYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosHoraCategorias());
        estadisticaHechosPorProvinciaYCategoriaRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciaCategorias());
        estadisticaHechosPorProvinciaYColeccionRepository.saveAll(procesadorEstadisticasHechos.getEstadisticasHechosProvinciasColecciones());
    }
}
