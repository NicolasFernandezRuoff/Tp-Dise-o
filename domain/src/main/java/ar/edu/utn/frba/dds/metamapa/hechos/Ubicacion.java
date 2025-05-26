package ar.edu.utn.frba.dds.metamapa.hechos;

import ar.edu.utn.frba.dds.metamapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metamapa.validadores.Validador;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Ubicacion {
    private String latitud;
    private String longitud;

    public Ubicacion(String latitud, String longitud) throws ObjetoNoNuloException {
        Validador.esNoNulo(Ubicacion.class, latitud, longitud);
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getUbicacion() {
        return "Latitud: " + latitud + ", Longitud: " + longitud;
    }
}
