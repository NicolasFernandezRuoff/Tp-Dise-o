package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public class FactoryCriterio {


    public static CriterioDePertenencia crear(FiltrosDTO filtros) {
        CriterioDePertenencia c = new CriterioSmoke();

        // Usamos isBlank porque puede ser que el usuario ya sea de malo o de tosco, pueda meter strings vacios, lo que
        // provocaría que se filtren cosas igual por cosas vacias sin sentido y siendo carga en el programa
        if (filtros.getCategoria() != null && !filtros.getCategoria().isBlank()) {
            c = c.and(new CriterioCategoria(new Categoria(filtros.getCategoria())));
        }

        if (filtros.getTitulo() != null && !filtros.getTitulo().isBlank()) {
            c = c.and(new CriterioTitulo(filtros.getTitulo()));
        }

        if (filtros.getFechaInicio() != null && filtros.getFechaFin() != null) {
            LocalDateTime inicio = LocalDateTime.parse(filtros.getFechaInicio());
            LocalDateTime fin = LocalDateTime.parse(filtros.getFechaFin());
            c = c.and(new CriterioFechaAcontecimiento(inicio, fin));
        }

        if (filtros.getLatitud() != null && filtros.getLongitud() != null) {
            Ubicacion ubi = new Ubicacion(filtros.getLongitud(), filtros.getLatitud());
            c = c.and(new CriterioUbicacion(ubi));
        }

        return c;
    }
}
