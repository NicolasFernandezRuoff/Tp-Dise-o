package ar.edu.utn.frba.dds.MetaMapa.hechos;

import lombok.AllArgsConstructor;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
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
