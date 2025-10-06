package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ElaboradorEstadisticasPorCategoria {

    public List<EstadisticasHechosCategorias> elaborarEstadicias(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias){
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Map<Long, Long> cantHechosPorCategoria = hechos.stream()
                .collect(Collectors.groupingBy(h -> h.getCategoria().getId(), Collectors.counting()));
    
        System.out.println(cantHechosPorCategoria);

        return categorias.stream()
                .map(c -> EstadisticasHechosCategorias.builder()
                        .fechaElaboracion(fechaEstadistica)
                        .categoria(c)
                        .cantidadHechos(cantHechosPorCategoria.getOrDefault(c.getId(), 0L))
                        .build())
                .toList();
    }
}