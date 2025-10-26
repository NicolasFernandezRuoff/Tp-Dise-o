package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class MayoriaSimple implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hechoEvaluado, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Obtener el total de fuentes disponibles en la colección
        if (cantidadTotalFuentes(coleccion) == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }

        // Para mayoría simple, necesitamos que más de la mitad de las fuentes tengan este hecho
        return cantidadFuentesConHechoIdentico(hechoEvaluado, hechosSimilares) >
                (cantidadTotalFuentes(coleccion) / 2.0);
    }

    @Override
    public String getNombre() {
        return "MAYORIA_SIMPLE";
    }
} 