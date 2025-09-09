package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ProcesadorEstadisticasHechosPorHoraCategoria {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;

    public ProcesadorEstadisticasHechosPorHoraCategoria(GestorHechos gestorHechos,
                                                    GestorCategorias gestorCategorias) {
        this.gestorHechos = gestorHechos;
        this.gestorCategorias = gestorCategorias;
    }

    public List<EstadisticasHechosHoraCategorias> crearEstadisticasDeHechosPorHoraYCategoria() {

    }
}
