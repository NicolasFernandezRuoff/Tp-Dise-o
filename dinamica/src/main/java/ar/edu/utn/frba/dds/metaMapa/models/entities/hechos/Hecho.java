package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.Ubicacion;
import jakarta.persistence.*;
import lombok.*;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "hecho")
public class Hecho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String titulo;

    @Column
    private String descripcion;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;

    @Column
    private LocalDateTime fechaAcontecimiento;

    @Column
    private LocalDateTime fechaAlta;


    @Column
    private OrigenHecho origen;


    @ManyToOne
    @JoinColumn(name = "id_contribuyente")
    private Contribuyente contribuyente;

    @Column
    private boolean eliminado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "multimedia", joinColumns = @JoinColumn(name = "multimedia_id", referencedColumnName = "id"))
    private List<String> multimedia;


    @Column
    private Long idFuente;

    @Column
    private LocalDateTime updateAt;

    private Hecho(Builder builder) {
        this.idFuente = builder.idFuente;
        this.titulo = builder.titulo;
        this.id = builder.id;
        this.descripcion = builder.descripcion;
        this.ubicacion = builder.ubicacion;
        this.fechaAcontecimiento = builder.fechaAcontecimiento;
        this.categoria = builder.categoria;
        this.origen = builder.origen;
        this.fechaAlta = builder.fechaAlta; // Fecha en la que se creó el hecho
        this.multimedia = builder.multimedia != null ? builder.multimedia : new ArrayList<>();
        this.contribuyente = builder.contribuyente != null ? builder.contribuyente : null;
        this.eliminado = builder.eliminado;
        this.updateAt = builder.updateAt; // Ultima modificación del hecho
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
        private LocalDateTime fechaAcontecimiento;
        private OrigenHecho origen;
        private List<String> multimedia;
        private LocalDateTime fechaAlta;
        private LocalDateTime updateAt;
        private Contribuyente contribuyente;
        private boolean eliminado;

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
        public Builder fechaAcontecimiento(LocalDateTime fechaAcontecimiento) {
            this.fechaAcontecimiento = fechaAcontecimiento;
            return this;
        }
        public Builder origen(OrigenHecho origen) {
            this.origen = origen;
            return this;
        }
        public Builder multimedia(List<String> multimedia) {
            this.multimedia = multimedia;
            return this;
        }
        public Builder updateAt(LocalDateTime updateAt) {
            this.updateAt = updateAt;
            return this;
        }
        public Builder contribuyente(Contribuyente contribuyente) {
            this.contribuyente = contribuyente;
            return this;
        }

        public Builder eliminado(boolean eliminado) {
            this.eliminado = eliminado;
            return this;
        }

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
                        "Longitud: " + this.getUbicacion().getLongitud());
    }

    public void agregarMultimedia(String multimedia) {
        this.multimedia.add(multimedia);
    }



}