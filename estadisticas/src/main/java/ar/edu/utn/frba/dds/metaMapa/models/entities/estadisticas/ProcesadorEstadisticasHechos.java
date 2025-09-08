package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProcesadorEstadisticasHechos {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;
    private GestorColecciones gestorColecciones;

    public ProcesadorEstadisticasHechos(GestorHechos gestorHechos,
                                        GestorCategorias gestorCategorias,
                                        GestorColecciones gestorColecciones) {
        this.gestorHechos = gestorHechos;
        this.gestorCategorias = gestorCategorias;
        this.gestorColecciones = gestorColecciones;
    }

    public void procesarEstadisticas() {
        
    }
}
