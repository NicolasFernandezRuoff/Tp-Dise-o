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


    public List<EstadisticasHechosHoraCategorias> elaborarEstadisticas(List<Coleccion> _c,
                                                                     List<Hecho> hechos,
                                                                     List<Categoria> categorias){
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Map<Long, Map<Integer, Long>> cantHechosPorCatYHora = hechos.stream()
                .collect(Collectors.groupingBy(h -> h.getCategoria().getId(),
                        Collectors.groupingBy(Hecho::getHora, Collectors.counting())));

        return categorias.stream()
                .flatMap(c ->
                            cantHechosPorCatYHora
                                    .getOrDefault(c.getId(), Collections.emptyMap())
                                    .entrySet()
                                    .stream()
                                    .map(e -> EstadisticasHechosHoraCategorias.builder()
                                            .hora(e.getKey())
                                            .categoria(c)
                                            .fechaElaboracion(fechaEstadistica)
                                            .cantidadHechos(e.getValue())
                                            .build()))
                .collect(Collectors.toList());
    }
}
