package ar.edu.utn.frba.dds.domain.personas;

import lombok.Builder;

import java.time.LocalDate;
import java.time.Period;
import java.util.Date;
import java.util.Objects;


@Builder
public class Contribuyente {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    // Contribuyente Anonimo
    public static Contribuyente crearCon() {
        return Contribuyente.builder().build();
    }

    // Contribuyente Identificado
    public static Contribuyente crearCon(String nombre, String apellido, LocalDate fechaNacimiento) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        return Contribuyente
                .builder()
                .nombre(nombre)
                .apellido(apellido)
                .fechaNacimiento(fechaNacimiento)
                .build();
    }
    public static Contribuyente crearCon(String nombre, LocalDate fechaNacimiento) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        return Contribuyente
                .builder()
                .nombre(nombre)
                .fechaNacimiento(fechaNacimiento)
                .build();
    }
    public static Contribuyente crearCon(String nombre, String apellido) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        return Contribuyente
                .builder()
                .nombre(nombre)
                .apellido(apellido)
                .build();
    }

    public int getEdad() {
        // Period es representa la diferencia entre 2 fechas sin tener en cuenta horas y minutos
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    // Por TRAZABILIDAD
    public void solictarEliminarUnHecho(){}

}