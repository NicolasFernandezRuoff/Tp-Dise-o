package ar.edu.utn.frba.dds.domain.personas;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;



public class Contribuyente {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    private Contribuyente(Builder builder) {
        this.nombre = builder.nombre;
        this.apellido = builder.apellido;
        this.fechaNacimiento = builder.fechaNacimiento;
    }

    public static Builder builder(){
        return new Builder();
    }

    public static class Builder{
        private String nombre;
        private String apellido;
        private LocalDate fechaNacimiento;

        public Builder nombre(String nombre){
            this.nombre = nombre;
            return this;
        }
        public Builder apellido(String apellido){
            this.apellido = apellido;
            return this;
        }
        public Builder fechaNacimiento(LocalDate fechaNacimiento){
            this.fechaNacimiento = fechaNacimiento;
            return this;
        }
        public Contribuyente build(){
            if (Objects.isNull(nombre) && (!Objects.isNull(apellido) || !Objects.isNull(fechaNacimiento)) ) {
                throw new IllegalArgumentException("El nombre es obligatorio.");
            }
            return new Contribuyente(this);
        }
    }

    public int getEdad() {
        // Period es representa la diferencia entre 2 fechas sin tener en cuenta horas y minutos
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

}