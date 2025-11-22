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

        System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Iniciando elaboración de estadísticas...");
        System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Total hechos recibidos: " + hechos.size());
        System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Total categorías recibidas: " + categorias.size());

        // Agrupar por nombre de categoría (más confiable que por ID)
        Map<String, Map<Integer, Long>> cantHechosPorCatYHora = hechos.stream()
                .filter(h -> h.getCategoria() != null && h.getCategoria().getNombre() != null)
                .collect(Collectors.groupingBy(h -> h.getCategoria().getNombre(),
                        Collectors.groupingBy(Hecho::getHora, Collectors.counting())));

        System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Hechos agrupados por categoría y hora: " + cantHechosPorCatYHora.size());
        cantHechosPorCatYHora.forEach((nombreCat, horasMap) -> {
            System.out.println("   - Categoría: " + nombreCat);
            horasMap.forEach((hora, cantidad) -> {
                System.out.println("     Hora " + hora + ": " + cantidad + " hechos");
            });
        });

        List<EstadisticasHechosHoraCategorias> resultado = categorias.stream()
                .filter(c -> c.getNombre() != null && cantHechosPorCatYHora.containsKey(c.getNombre()))
                .flatMap(c -> {
                    Map<Integer, Long> horasMap = cantHechosPorCatYHora.get(c.getNombre());
                    return horasMap.entrySet().stream()
                            .map(e -> {
                                System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Creando estadística: Categoría=" + c.getNombre() + " (ID: " + c.getId() + "), Hora=" + e.getKey() + ", Cantidad=" + e.getValue());
                                return EstadisticasHechosHoraCategorias.builder()
                                        .hora(e.getKey())
                                        .categoria(c)
                                        .fechaElaboracion(fechaEstadistica)
                                        .cantidadHechos(e.getValue())
                                        .build();
                            });
                })
                .collect(Collectors.toList());
        
        System.out.println(" [ElaboradorEstadisticasPorHoraYCategoria] Estadísticas generadas: " + resultado.size());
        return resultado;
    }
}
