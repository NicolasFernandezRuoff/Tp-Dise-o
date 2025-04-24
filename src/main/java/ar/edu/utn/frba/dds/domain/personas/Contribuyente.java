package ar.edu.utn.frba.dds.domain.personas;

import java.time.LocalDate;
import java.time.Period;
import java.util.Date;
import java.util.Objects;

public class Contribuyente {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    // Contribuyente Anonimo
    public Contribuyente() { }

    // Contribuyente Identificado
    public Contribuyente(String nombre, String apellido, LocalDate fechaNacimiento) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getEdad() {
        // Period es representa la diferencia entre 2 fechas sin tener en cuenta horas y minutos
        // y el between viene con el XD
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    // Por TRAZABILIDAD
    public void solictarEliminarUnHecho(){}

}