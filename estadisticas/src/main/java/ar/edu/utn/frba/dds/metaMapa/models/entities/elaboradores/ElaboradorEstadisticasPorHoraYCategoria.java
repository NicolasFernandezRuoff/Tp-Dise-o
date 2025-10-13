package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ElaboradorEstadisticasPorHoraYCategoria {


    public List<EstadisticasHechosHoraCategorias> elaborarEstadicias(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias){
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Map<Categoria, Map<Integer, Long>> cantHechosPorCatYHora = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria,
                        Collectors.groupingBy(Hecho::getHora, Collectors.counting())));

        return categorias.stream()
                .flatMap(c -> IntStream.range(0, 24)
                        .mapToObj(h -> {
                            long cantidad = cantHechosPorCatYHora
                                    .getOrDefault(c, Collections.emptyMap())
                                    .getOrDefault(h, 0L);

                            return EstadisticasHechosHoraCategorias.builder()
                                    .hora(h)
                                    .categoria(c)
                                    .fechaElaboracion(fechaEstadistica)
                                    .cantidadHechos(cantidad)
                                    .build();
                        }))
                .toList();
    }
}
