package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="hecho")
public class Hecho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Incremental (1,1)

    @ManyToOne
    @JoinColumn(name="fuente_id", referencedColumnName = "id")
    private Fuente fuente; // ToDo

    @Column
    private Long idPorFuente;

    @Column(name="titulo")
    private String titulo; // Column

    @Column(name="descripcion", columnDefinition = "TEXT")
    private String descripcion; // Column ver que tan largo puede ser

    @ManyToOne
    @JoinColumn(name="categoria_id", referencedColumnName = "id")
    private Categoria categoria; // manyToOne

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name="ubicacion_id", referencedColumnName = "id")
    private Ubicacion ubicacion;

    @Column(name="fechaAcontecimiento")
    private LocalDateTime fechaAcontecimiento; // Column

    /*
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name="hecho_etiqueta", joinColumns = @JoinColumn(name="hecho_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name="etiqueta_id", referencedColumnName = "id")
    )*/
    @Transient
    private List<Etiqueta> etiquetas;

    @Column(name="fechaAlta")
    private LocalDateTime fechaAlta; // Column

    @ManyToOne
    @JoinColumn(name = "contr_id")
    private Contribuyente contribuyente; // Column

    @Column(name="eliminado")
    private boolean eliminado; // Column

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name="multimedia", joinColumns = @JoinColumn(name="hecho_id"))
    @Column(name="multimedia")
    private List<String> multimedia; // Column


    @Column(name="ultimaModificacion")
    private LocalDateTime updateAt; // Column

    private Hecho(Builder builder) {
        this.id = builder.id;
        this.fuente = builder.fuente;
        this.titulo = builder.titulo;
        this.idPorFuente = builder.idPorFuente;
        this.descripcion = builder.descripcion;
        this.ubicacion = builder.ubicacion;
        this.fechaAcontecimiento = builder.fechaAcontecimiento;
        this.categoria = builder.categoria;
        this.fechaAlta = builder.fechaAlta; // Fecha en la que se creó el hecho
        this.etiquetas = builder.etiquetas != null ? builder.etiquetas : new ArrayList<>();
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
        private Long idPorFuente;
        private Fuente fuente;
        private String titulo;
        private String descripcion;
        private Categoria categoria;
        private Ubicacion ubicacion;
        private LocalDateTime fechaAcontecimiento;
        private List<Etiqueta> etiquetas;
        private List<String> multimedia;
        private LocalDateTime fechaAlta;
        private LocalDateTime updateAt;
        private Contribuyente contribuyente;
        private boolean eliminado;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        public Builder idPorFuente(Long idPorFuente) {
            this.idPorFuente = idPorFuente;
            return this;
        }
        public Builder fuente(Fuente fuente) {
            this.fuente = fuente;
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
        public Builder etiquetas(List<Etiqueta> etiquetas) {
            this.etiquetas = etiquetas;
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
        public Builder Contribuyente(Contribuyente contribuyente) {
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
                        "Longitud: " + this.getUbicacion().getLongitud() + "\n" +
                        "Etiquetas: " + this.getEtiquetas());
    }

    public void agregarMultimedia(String multimedia) {
        this.multimedia.add(multimedia);
    }

    public void agregarEtiqueta(Etiqueta etiqueta){
        etiquetas.add(etiqueta);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Hecho hecho = (Hecho) o;
        return Objects.equals(titulo, hecho.titulo) &&
                Objects.equals(categoria, hecho.categoria) &&
                Objects.equals(ubicacion.getLatitud(), hecho.ubicacion.getLatitud()) &&
                Objects.equals(ubicacion.getLongitud(), hecho.ubicacion.getLongitud()) &&
                Objects.equals(fechaAcontecimiento, hecho.fechaAcontecimiento);
    }

    @Override
    public int hashCode() {
        // 4. Generar un hash a partir de los MISMOS atributos usados en equals()
        return Objects.hash(titulo, categoria, ubicacion.getLatitud(), ubicacion.getLongitud(), fechaAcontecimiento);
    }
}