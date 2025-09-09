package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.IGestor;

import java.util.ArrayList;
import java.util.List;

public class ProcesadorEstadisticasSolicitudes {
    private List<IGestor> gestoresSolicitudes;

    public ProcesadorEstadisticasSolicitudes() {
        this.gestoresSolicitudes = new ArrayList<>();
    }

    public void agregarGestor(IGestor gestor) {
        this.gestoresSolicitudes.add(gestor);
    }

    public void agregarTodosLosGestores(List<IGestor> gestores) {
        gestoresSolicitudes.addAll(gestores);
    }


}
