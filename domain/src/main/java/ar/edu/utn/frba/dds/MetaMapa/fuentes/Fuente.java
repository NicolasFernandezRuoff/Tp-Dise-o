package fuentes;

import hechos.Hecho;

import java.util.List;

public interface Fuente {
    public void cargarHechos();
    public List<Hecho> obtenerHechos();
}