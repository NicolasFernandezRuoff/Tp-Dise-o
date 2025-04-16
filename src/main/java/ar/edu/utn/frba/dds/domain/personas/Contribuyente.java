package ar.edu.utn.frba.dds.domain.personas;

import java.util.Objects;

public class Contribuyente {
    private String nombre;
    private String apellido;
    private int edad;

    // Contribuyente Anonimo
    public Contribuyente() { }

    // Contribuyente Identificado
    public Contribuyente(String nombre, String apellido, int edad) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
    }
    public void solicitarEliminacion(){
        // ToDo: esperar la respuesta de los Nachos
    }
}