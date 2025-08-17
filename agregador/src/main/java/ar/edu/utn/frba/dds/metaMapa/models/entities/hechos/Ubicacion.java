package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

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

}
