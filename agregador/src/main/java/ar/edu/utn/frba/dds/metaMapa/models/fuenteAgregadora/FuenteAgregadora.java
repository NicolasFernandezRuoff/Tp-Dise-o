package models.fuenteAgregadora;

import fuentes.Fuente;
import hechos.Hecho;

import java.util.List;

public class FuenteAgregadora implements Fuente {

    @Override
    public void cargarHechos() {
    }

    @Override
    public List<Hecho> obtenerHechos() {
        return List.of();
    }
}