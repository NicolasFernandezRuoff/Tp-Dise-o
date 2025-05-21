package ar.edu.utn.frba.dds.MetaMapa.personas;


import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

import lombok.Getter;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.CampoObligatorioException;



public class Contribuyente {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    private Contribuyente(Builder builder) {
        this.nombre = builder.nombre;
        this.apellido = builder.apellido;
        this.fechaNacimiento = builder.fechaNacimiento;
    }

    // Contribuyente Identificado
    public static Contribuyente crearCon(String nombre, String apellido, LocalDate fechaNacimiento) throws CampoObligatorioException{
        if (Objects.isNull(nombre)) {
            throw new CampoObligatorioException(nombre);
        }

        return Contribuyente
                .builder()
                .nombre(nombre)
                .apellido(apellido)
                .fechaNacimiento(fechaNacimiento)
                .build();
    }

    public static Contribuyente crearCon(String nombre, LocalDate fechaNacimiento) throws CampoObligatorioException {
        if (Objects.isNull(nombre)) {
            throw new CampoObligatorioException(nombre);
        }
        return Contribuyente
                .builder()
                .nombre(nombre)
                .fechaNacimiento(fechaNacimiento)
                .build();
    }

    public static Contribuyente crearCon(String nombre, String apellido) throws  CampoObligatorioException{
        if (Objects.isNull(nombre)) {
            throw new CampoObligatorioException(nombre);
        }
        return Contribuyente
                .builder()
                .nombre(nombre)
                .apellido(apellido)
                .build();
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
              // TODO AGREGAR LA EXCEPTION PERSONALIZADA
            }
            return new Contribuyente(this);
        }
    }

    public int getEdad() {
        // Period es representa la diferencia entre 2 fechas sin tener en cuenta horas y minutos
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

}