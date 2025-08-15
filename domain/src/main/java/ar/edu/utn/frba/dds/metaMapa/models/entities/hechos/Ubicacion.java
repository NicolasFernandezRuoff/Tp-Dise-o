package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public class Ubicacion {
    private final String latitud;
    private final String longitud;


    public Ubicacion(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getLatitud() {
        return latitud;
    }

    public String getLongitud() {
        return longitud;
    }

    //public String getUbicacion() {
        //return "Latitud: " + latitud + ", Longitud: " + longitud;
    //}
}
