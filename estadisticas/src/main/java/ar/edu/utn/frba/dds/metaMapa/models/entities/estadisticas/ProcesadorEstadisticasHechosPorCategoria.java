package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Setter
@Getter
public class ProcesadorEstadisticasHechosPorCategoria {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;

    public ProcesadorEstadisticasHechosPorCategoria(GestorHechos gestorHechos,
                                                    GestorCategorias gestorCategorias) {
        this.gestorHechos = gestorHechos;
        this.gestorCategorias = gestorCategorias;
    }

    public List<EstadisticasHechosCategorias> crearEstadisticasDeHechosSegunCategoria() {
        List<Hecho> hechos = gestorHechos.getHechos();
        List<Categoria> categorias = gestorCategorias.getCategorias();

        // Agrupar hechos por categoría :D
        Map<Categoria, Long> hechosPorCategoria = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria, Collectors.counting()));

        return categorias.stream()
                .map(categoria -> { // Si hay alguna categoria que no tiene ningun hecho asignado, asignamos 0
                    long cantidad = hechosPorCategoria.getOrDefault(categoria, 0L);
                    return EstadisticasHechosCategorias.builder()
                            .nombreCategoria(categoria.getNombre())
                            .cantidadHechos(cantidad)
                            .fechaElaboracion(LocalDateTime.now())
                            .build();
                })
                .toList();
    }
}
