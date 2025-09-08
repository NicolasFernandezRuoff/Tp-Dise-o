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
        List<Hecho> hechos = gestorHechos.getHechos();
        List<Categoria> categorias = gestorCategorias.getCategorias();

        Map<Categoria, Map<Integer, Long>> hechosPorCategoriaYHora = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria,
                        Collectors.groupingBy(Hecho::getHora, Collectors.counting())));

        return categorias.stream()
                .flatMap(categoria -> {
                    Map<Integer, Long> hechosPorHora = hechosPorCategoriaYHora.getOrDefault(categoria, Map.of());
                    return IntStream.range(0, 24) // Genero incluso para las horas que no están
                            .mapToObj(hora -> EstadisticasHechosHoraCategorias.builder()
                                    .nombreCategoria(categoria.getNombre())
                                    .hora(hora)
                                    .cantidadHechos(hechosPorHora.getOrDefault(hora, 0L))
                                    .fechaElaboracion(LocalDateTime.now())
                                    .build()
                            );
                })
                .toList();
    }
}
