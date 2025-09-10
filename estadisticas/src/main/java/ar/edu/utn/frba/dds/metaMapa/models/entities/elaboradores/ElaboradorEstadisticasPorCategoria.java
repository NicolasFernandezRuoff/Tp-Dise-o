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

        Map<Categoria, Long> cantHechosPorCategoria = hechos
                .stream().collect(Collectors.groupingBy(Hecho::getCategoria, Collectors.counting()));

        return categorias.stream()
                .map(c -> EstadisticasHechosCategorias.builder()
                        .fechaElaboracion(fechaEstadistica)
                        .categoria(c)
                        .cantidadHechos(cantHechosPorCategoria.getOrDefault(c, 0L))
                        .build())
                .toList();
    }
}
