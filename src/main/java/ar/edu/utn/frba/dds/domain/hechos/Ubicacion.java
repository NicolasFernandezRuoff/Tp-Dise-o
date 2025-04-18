package ar.edu.utn.frba.dds.domain.hechos;

public class Ubicacion {
    private String latitud;
    private String longitud;

    public Ubicacion(String latitud, String longitud){
        this.latitud = latitud;
        this.longitud = longitud;
    }


    public String getLatitud() {return latitud;}
    public String getLongitud() {return longitud;}
    public void setLatitud(String latitud) {this.latitud = latitud;}
    public void setLongitud(String longitud) {this.longitud = longitud;}

    public String getUbicacion() {
        return "Latitud: " + latitud + ", Longitud: " + longitud;
    }
}
