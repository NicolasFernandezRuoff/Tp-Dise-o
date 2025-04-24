package ar.edu.utn.frba.dds.domain.hechos;


import ar.edu.utn.frba.dds.domain.validadores.Validador;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
    @Setter
    private boolean eliminado;
    private List<String> multimedia;

    // TODO: Arreglar lo del constructor, pero antes esperar que contesten los Nacho's
    public Hecho(String titulo, String descripcion, Ubicacion ubicacion, LocalDate fechaDeAcontecimiento, Categoria categoria, OrigenHecho origen) {
        Validador.esNoNulo(Hecho.class, titulo, descripcion, ubicacion, fechaDeAcontecimiento, categoria);
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.fechaAcontecimiento = fechaDeAcontecimiento;
        this.categoria = categoria;
        this.origen = origen;
        this.fechaAlta = LocalDateTime.now();
        this.etiquetas = new ArrayList<>();
        this.eliminado = false;
        this.multimedia = new ArrayList<>();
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