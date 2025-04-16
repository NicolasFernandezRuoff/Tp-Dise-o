package ar.edu.utn.frba.dds.domain.hechos;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Hecho {

    @CsvBindByName(column = "Título")
    private String titulo;

    @CsvBindByName(column = "Descripción")
    private String descripcion;

    @CsvBindByName(column = "Categoría")
    private String categoria;

    @CsvBindByName(column = "Latitud")
    private String latitud;

    @CsvBindByName(column = "Longitud")
    private String longitud;

    @CsvBindByName(column = "Fecha del hecho")
    @CsvDate("dd/MM/yyyy")
    private LocalDate fechaAcontecimiento;

    public Hecho() {}

    // ToDo: Implementar la Fecha de Alta del Hecho (new Date) y lo de los criterios!
    public void m() { // ToDo: Implementar la Fecha de Alta del Hecho (new Date) y lo de los criterios!
        System.out.println(
                "Título: " + this.getTitulo() + ", " + "Descripción: " + this.getDescripcion() + ", " +
                        "Categoria: " + this.getCategoria() + ", " +
                        "Fecha: " + this.getFechaAcontecimiento() + ", " +
                        "Latitud: " + this.getLatitud() + ", " +
                        "longitud: " + this.getLongitud());
    }
}
