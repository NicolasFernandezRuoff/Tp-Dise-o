package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
public class Hecho {
    private final String titulo;
    private String descripcion;
    private Categoria categoria;
    private Ubicacion ubicacion;
    private LocalDateTime fechaAcontecimiento;
    private List<Etiqueta> etiquetas;
    private LocalDateTime fechaAlta;
    private OrigenHecho origen;
    @Setter
    private Long idContribuyente;
    @Setter
    private boolean eliminado;
    @Setter
    private boolean consensuado;
    private List<String> multimedia;
    @Getter
    private Long idFuente;
    @Getter
    @Setter
    private Long id;
    @Setter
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
        this.fechaAlta = builder.fechaAlta;
        this.etiquetas = builder.etiquetas != null ? builder.etiquetas : new ArrayList<>();
        this.multimedia = builder.multimedia != null ? builder.multimedia : new ArrayList<>();
        this.idContribuyente = builder.idContribuyente;
        this.eliminado = builder.eliminado;
        this.consensuado = builder.consensuado;
        this.updateAt = builder.updateAt;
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
        private List<Etiqueta> etiquetas;
        private List<String> multimedia;
        private LocalDateTime fechaAlta;
        private LocalDateTime updateAt;
        private Long idContribuyente;
        private boolean eliminado;
        private boolean consensuado = false;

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

        public Builder consensuado(boolean consensuado) {
            this.consensuado = consensuado;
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
                        "Etiquetas: " + this.getEtiquetas() + "\n" +
                        "Consensuado: " + this.isConsensuado() + "\n");
    }

    public void agregarMultimedia(String multimedia) {
        this.multimedia.add(multimedia);
    }

    public void agregarEtiqueta(Etiqueta etiqueta){
        etiquetas.add(etiqueta);
    }

}