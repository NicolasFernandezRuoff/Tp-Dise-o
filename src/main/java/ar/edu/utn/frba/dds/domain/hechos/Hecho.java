package ar.edu.utn.frba.dds.domain.hechos;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
public class Hecho {

    private String titulo;

    private String descripcion;

    private Categoria categoria;

    private Ubicacion ubicacion;

    //////////////////////////////////

    private LocalDate fechaAcontecimiento;

    private List<String> etiquetas;

    private LocalDateTime fechaAlta;

    private OrigenHecho origen;


    public Hecho(String s, String string, Categoria categoria, Ubicacion ubicacion, LocalDate date) {
        this.titulo = s;
        this.descripcion = string;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaAcontecimiento = date;
    }

    //todo ver el tipo de categoria (si l odejamos como categoria o string)
    public Hecho(String titulo, String descripcion, Ubicacion ubicacion, LocalDate fechaDeAcontecimiento, Categoria categoria, OrigenHecho origen) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.fechaAcontecimiento = fechaDeAcontecimiento;
        this.fechaAlta = LocalDateTime.now();
        this.categoria = categoria;
        this.origen = origen;
        this.etiquetas = new ArrayList<>();
    }

    public void mostrar() {
        System.out.println(
                        "Título: " + this.getTitulo() + ",\n" + "Descripción: " + this.getDescripcion() + ",\n" +
                        "Categoria: " + this.getCategoria().getDescripcion() + ",\n" +
                        "Fecha: " + this.getFechaAcontecimiento() + ",\n" +
                                "Latitud: " + this.getUbicacion().getLatitud() + ",\n" +
                                "Longitud: " + this.getUbicacion().getLongitud() + "\n" +
                                "Etiquetas: " + this.getEtiquetas());

    }


    public void agregarEtiqueta(String etiqueta){
        etiquetas.add(etiqueta);
    }


}