package ar.edu.utn.frba.dds.domain;

import java.time.LocalDate;
import java.util.List;

public class Hecho {
    private String titulo;
    private String descripcion;
    private Ubicacion ubicacion;
    private LocalDate fecha;
    private OrigenHecho origen;
    private Categoria categoria;
    private List<String> multimedia;

    public Hecho(String titulo, String descripcion, Ubicacion ubicacion, LocalDate fecha, Categoria categoria, OrigenHecho origen) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.fecha = fecha;
        this.origen = origen;
        this.categoria = categoria;
    }


}