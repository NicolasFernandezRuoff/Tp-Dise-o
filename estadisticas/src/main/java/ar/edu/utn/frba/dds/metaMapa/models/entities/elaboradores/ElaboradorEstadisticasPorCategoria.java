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

    public List<EstadisticasHechosCategorias> elaborarEstadisticas(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias){
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        // Contar hechos por categoría
        Map<Long, Long> cantHechosPorCategoria = hechos.stream()
                .collect(Collectors.groupingBy(h -> h.getCategoria().getId(), Collectors.counting()));

        // Crear estadísticas solo para categorías que tienen hechos
        return cantHechosPorCategoria.entrySet().stream()
                .map(entry -> {
                    Categoria categoria = categorias.stream()
                            .filter(c -> c.getId().equals(entry.getKey()))
                            .findFirst()
                            .orElse(null);
                    
                    if (categoria != null) {
                        return EstadisticasHechosCategorias.builder()
                                .fechaElaboracion(fechaEstadistica)
                                .categoria(categoria)
                                .cantidadHechos(entry.getValue())
                                .build();
                    }
                    return null;
                })
                .filter(estadistica -> estadistica != null)
                .toList();
    }
}