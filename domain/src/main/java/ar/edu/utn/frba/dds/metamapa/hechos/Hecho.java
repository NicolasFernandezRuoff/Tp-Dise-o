package ar.edu.utn.frba.dds.MetaMapa.hechos;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.personas.Contribuyente;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;


@Getter
public class Hecho {
    private final String titulo;
    private String descripcion;
    private Categoria categoria;
    private Ubicacion ubicacion;
    private LocalDate fechaAcontecimiento;
    private List<Etiqueta> etiquetas;
    private LocalDateTime fechaAlta;
    private OrigenHecho origen;
    //@Setter
    //private Contribuyente contribuyente; // Trazabilidad
    @Setter
    private boolean eliminado;
    private List<String> multimedia;
    @Getter
    private Long idFuente;
    @Setter
    private Long id;

    private Hecho(Builder builder) {
        this.idFuente = builder.idFuente;
        this.titulo = builder.titulo;
        this.descripcion = builder.descripcion;
        this.ubicacion = builder.ubicacion;
        this.fechaAcontecimiento = builder.fechaAcontecimiento;
        this.categoria = builder.categoria;
        this.origen = builder.origen;
        this.fechaAlta = builder.fechaAlta;
        this.etiquetas = builder.etiquetas != null ? builder.etiquetas : new ArrayList<>();
        this.multimedia = builder.multimedia != null ? builder.multimedia : new ArrayList<>();
        // this.contribuyente = builder.contribuyente;
        this.eliminado = false;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long idFuente;
        private String titulo;
        private String descripcion;
        private Categoria categoria;
        private Ubicacion ubicacion;
        private LocalDate fechaAcontecimiento;
        private OrigenHecho origen;
        private List<Etiqueta> etiquetas;
        private List<String> multimedia;
        private LocalDateTime fechaAlta;
        // private Contribuyente contribuyente;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        public Builder idFuente(Long idFuente) {
            this.idFuente = idFuente;
            return this;
        }
        public Builder titulo(String titulo) {
            this.titulo = titulo;
            return this;
        }
        public Builder descripcion(String descripcion) {
            this.descripcion = descripcion;
            return this;
        }
        public Builder categoria(Categoria categoria) {
            this.categoria = categoria;
            return this;
        }
        public Builder ubicacion(Ubicacion ubicacion) {
            this.ubicacion = ubicacion;
            return this;
        }
        public Builder fechaAcontecimiento(LocalDate fechaAcontecimiento) {
            this.fechaAcontecimiento = fechaAcontecimiento;
            return this;
        }
        public Builder origen(OrigenHecho origen) {
            this.origen = origen;
            return this;
        }
        public Builder etiquetas(List<Etiqueta> etiquetas) {
            this.etiquetas = etiquetas;
            return this;
        }
        public Builder multimedia(List<String> multimedia) {
            this.multimedia = multimedia;
            return this;
        }
//      public Builder contribuyente(Contribuyente contribuyente) {
//          this.contribuyente = contribuyente;
//          return this;
//      }

        public Builder fechaAlta(LocalDateTime fechaAlta) {
            this.fechaAlta = fechaAlta;
            return this;
        }

        public Hecho build() {
            return new Hecho(this);
        }
    }

    public void mostrar() {
        System.out.println(
                "Título: " + this.getTitulo() + ",\n" +
                        "Descripción: " + this.getDescripcion() + ",\n" +
                        "Categoria: " + this.getCategoria().getDescripcion() + ",\n" +
                        "Fecha: " + this.getFechaAcontecimiento() + ",\n" +
                        "Latitud: " + this.getUbicacion().getLatitud() + ",\n" +
                        "Longitud: " + this.getUbicacion().getLongitud() + "\n" +
                        "Etiquetas: " + this.getEtiquetas() + "\n");
    }

    public void agregarMultimedia(String multimedia) {
        this.multimedia.add(multimedia);
    }

    public void agregarEtiqueta(Etiqueta etiqueta){
        etiquetas.add(etiqueta);
    }

}