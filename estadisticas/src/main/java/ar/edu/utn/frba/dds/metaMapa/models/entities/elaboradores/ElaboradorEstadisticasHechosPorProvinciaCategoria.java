package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ElaboradorEstadisticasHechosPorProvinciaCategoria {
   public List<EstadisticasHechosProvinciaCategorias> elaborarEstadicias(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias){
//        LocalDateTime fechaEstadistica = LocalDateTime.now();
//        Set<String> provincias = hechos.stream()
//                .map(Hecho::getNombreProvincia)
//                .collect(Collectors.toSet());
//
//        Map<Categoria, Map<String, Long>> cantHechosPorProvYCat = hechos.stream()
//                .collect(Collectors.groupingBy(Hecho::getCategoria,
//                        Collectors.groupingBy(Hecho::getNombreProvincia, Collectors.counting())));
//
//        return categorias.stream()
//                .flatMap(c -> provincias.stream()
//                        .map(p -> {
//                            long cantidad = cantHechosPorProvYCat
//                                    .getOrDefault(c, Collections.emptyMap())
//                                    .getOrDefault(p, 0L);
//
//                            return EstadisticasHechosProvinciaCategorias.builder()
//                                    .categoria(c)
//                                    .fechaElaboracion(fechaEstadistica)
//                                    .nombreProvincia(p)
//                                    .cantidadHechos(cantidad)
//                                    .build();
//                        }))
//                .toList();
       return  null;
//
   }
}
