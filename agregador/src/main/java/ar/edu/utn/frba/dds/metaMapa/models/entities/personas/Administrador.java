package ar.edu.utn.frba.dds.metaMapa.models.entities.personas;

import lombok.Getter;

@Getter
public class Administrador { // Por TRAZABILIDAD
    private final String nombre;
    private final String apellido;
    private final Integer identificador;

    public Administrador(String nombre, String apellido, Integer identificador) {

        this.identificador = identificador;
        this.apellido = apellido;
        this.nombre = nombre;
    }
}