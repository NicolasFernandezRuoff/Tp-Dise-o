package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;

import java.time.LocalDateTime;

public class FactoryFiltros {


    public static Filtro crear(FiltrosDTO filtros) {
        Filtro c = new FiltroSmoke();

        // Usamos isBlank porque puede ser que el usuario ya sea de malo o de tosco, pueda meter strings vacios, lo que
        // provocaría que se filtren cosas igual por cosas vacias sin sentido y siendo carga en el programa
        if (filtros.getCategoria() != null && !filtros.getCategoria().isBlank()) {
            c = c.and(new FiltroCategoria(new Categoria(filtros.getCategoria())));
        }

        if (filtros.getTitulo() != null && !filtros.getTitulo().isBlank()) {
            c = c.and(new FiltroTitulo(filtros.getTitulo()));
        }

        if (filtros.getFechaInicio() != null && filtros.getFechaFin() != null) {
            LocalDateTime inicio = LocalDateTime.parse(filtros.getFechaInicio());
            LocalDateTime fin = LocalDateTime.parse(filtros.getFechaFin());
            c = c.and(new FiltroFechaAcontecimiento(inicio, fin));
        }

        if (filtros.getLatitud() != null && filtros.getLongitud() != null) {
            Ubicacion ubi = new Ubicacion(filtros.getLongitud(), filtros.getLatitud());
            c = c.and(new FiltroUbicacion(ubi));
        }

        return c;
    }
}
