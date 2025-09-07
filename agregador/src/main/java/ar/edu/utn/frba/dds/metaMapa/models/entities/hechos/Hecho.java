package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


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
    @Getter

    private Long idFuente; // ToDo
    private Long idHechoPorFuente; // ToDo

    @Column(name="titulo")
    private String titulo; // Column

    @Column(name="descripcion")
    private String descripcion; // Column ver que tan largo puede ser

    @ManyToOne
    @JoinColumn(name="categoria_id", referencedColumnName = "id")
    private Categoria categoria; // manyToOne

    @ManyToOne
    @JoinColumn(name="ubicacion_id", referencedColumnName = "id")
    private Ubicacion ubicacion; // manyToOne

    @Column(name="fechaAcontecimiento")
    private LocalDateTime fechaAcontecimiento; // Column

    @ManyToMany
    @JoinTable(
            name="hecho_etiqueta", joinColumns = @JoinColumn(name="hecho_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name="etiqueta_id", referencedColumnName = "id")
    )
    private List<Etiqueta> etiquetas;

    @Column(name="fechaAlta")
    private LocalDateTime fechaAlta; // Column

    @Enumerated(EnumType.STRING)
    @Column(name="origen")
    private OrigenHecho origen; // Column

    // ToDo
    private Long idContribuyente; // Column

    @Column(name="eliminado")
    private boolean eliminado; // Column

    @ElementCollection
    @CollectionTable(name="multimedia", joinColumns = @JoinColumn(name="hecho_id"))
    @Column(name="multimedia")
    private List<String> multimedia; // Column


    @Column(name="ultimaModificacion")
    private LocalDateTime updateAt; // Column

    private Hecho(Builder builder) {
        this.id = builder.id;
        this.idFuente = builder.idFuente;
        this.titulo = builder.titulo;
        this.idHechoPorFuente = builder.idHechoPorFuente;
        this.descripcion = builder.descripcion;
        this.ubicacion = builder.ubicacion;
        this.fechaAcontecimiento = builder.fechaAcontecimiento;
        this.categoria = builder.categoria;
        this.origen = builder.origen;
        this.fechaAlta = builder.fechaAlta; // Fecha en la que se creó el hecho
        this.etiquetas = builder.etiquetas != null ? builder.etiquetas : new ArrayList<>();
        this.multimedia = builder.multimedia != null ? builder.multimedia : new ArrayList<>();
        this.idContribuyente = builder.idContribuyente != null ? builder.idContribuyente : null;
        this.eliminado = builder.eliminado;
        this.updateAt = builder.updateAt; // Ultima modificación del hecho
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long idHechoPorFuente;
        private Long idFuente;
        private String titulo;
        private String descripcion;
        private Categoria categoria;
        private Ubicacion ubicacion;
        private LocalDateTime fechaAcontecimiento;
        private OrigenHecho origen;
        private List<Etiqueta> etiquetas;
        private List<String> multimedia;
        private LocalDateTime fechaAlta;
        private LocalDateTime updateAt;
        private Long idContribuyente;
        private boolean eliminado;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        public Builder idHechoPorFuente(Long idHechoPorFuente) {
            this.idHechoPorFuente = idHechoPorFuente;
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
        public Builder idContribuyente(Long idContribuyente) {
            this.idContribuyente = idContribuyente;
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

}