package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class ConsensoAbsoluto implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hechoEvaluado, List<Hecho> hechosSimilares, Coleccion coleccion) {
        if (cantidadTotalFuentes(coleccion) == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }

        return this.cantidadFuentesConHechoIdentico(hechoEvaluado, hechosSimilares) == cantidadTotalFuentes(coleccion);
    }

    @Override
    public String getNombre() {
        return "CONSENSO_ABSOLUTO";
    }
} 