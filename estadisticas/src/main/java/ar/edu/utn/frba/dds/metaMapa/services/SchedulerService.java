package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.estadisticas.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SchedulerService implements ISchedulerService {
    @Autowired
    private IEstadisticaService estadisticaService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ColeccionRepository coleccionRepository;

    @Override
    public void procesarEstadisticas(){
        ProcesadorEstadisticasHechos procesador = new ProcesadorEstadisticasHechos();
        procesador.obtenerEstadisticas();
        this.actualizarDimensiones(procesador);
    }

    private void actualizarDimensiones(ProcesadorEstadisticasHechos procesador) {
        this.categoriaRepository.saveAll(procesador.getCategorias());
        this.coleccionRepository.saveAll(procesador.getColecciones());
        this.estadisticaService.actualizarEstadisticas(procesador);
    }
}
