package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISchedulerService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class SchedulerService implements ISchedulerService {
    @Autowired
    private IEstadisticaService estadisticaService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ColeccionRepository coleccionRepository;

    @Autowired
    private ProcesadorEstadisticasHechos procesadorEstadisticasHechos;

    @Override
    @CacheEvict(value = {"hechoPorProvinciaYCategoria", "EstadisticasPorHoraYCategoria", "EstadisticasPorCategoria","EstadisticasPorProvColec" }, allEntries = true)
    public void procesarEstadisticas() {
        try {
            procesadorEstadisticasHechos.obtenerEstadisticas();
            ProcesadorEstadisticasSolicitudes procesadorSolis = new ProcesadorEstadisticasSolicitudes();
            procesadorSolis.obtenerEstadisticas();
            this.actualizarDimensiones(procesadorEstadisticasHechos, procesadorSolis);
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar estadísticas: " + e.getMessage(), e);
        }
    }

    private void actualizarDimensiones(ProcesadorEstadisticasHechos procesadorHechos,
                                       ProcesadorEstadisticasSolicitudes procesadorSolis) {
        this.categoriaRepository.saveAll(procesadorHechos.getCategorias());
        this.coleccionRepository.saveAll(procesadorHechos.getColecciones());
        this.estadisticaService.actualizarEstadisticas(procesadorHechos, procesadorSolis);
    }
}
