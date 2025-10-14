package ar.edu.utn.frba.dds.metaMapa.services.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;

public interface IEstadisticaService {
    void actualizarEstadisticas(ProcesadorEstadisticasHechos procesadorEstadisticasHechos,
                                ProcesadorEstadisticasSolicitudes procesadorEstadisticasSolicitudes);
}
