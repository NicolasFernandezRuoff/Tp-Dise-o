package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.IGestor;

import java.util.ArrayList;
import java.util.List;

public class ProcesadorEstadisticasHechos<T> {
    private List<IGestor> gestoresDeHechos;

    public ProcesadorEstadisticasHechos() {
        this.gestoresDeHechos = new ArrayList<>();
    }

    public void agregarGestor(IGestor gestor) {
        this.gestoresDeHechos.add(gestor);
    }

    public void agregarTodosLosGestores(List<IGestor> gestores) {
        gestoresDeHechos.addAll(gestores);
    }
}
