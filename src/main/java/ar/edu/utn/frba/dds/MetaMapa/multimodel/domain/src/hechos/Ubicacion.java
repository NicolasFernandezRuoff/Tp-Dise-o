package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores.Validador;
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
