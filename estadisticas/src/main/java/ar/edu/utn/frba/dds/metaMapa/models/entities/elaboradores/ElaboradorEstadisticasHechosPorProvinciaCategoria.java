package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ElaboradorEstadisticasHechosPorProvinciaCategoria {
   public List<EstadisticasHechosProvinciaCategorias> elaborarEstadisticas(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias) {
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Iniciando elaboración de estadísticas...");
        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Total hechos recibidos: " + hechos.size());
        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Total categorías recibidas: " + categorias.size());
        
        // Agrupar hechos por nombre de categoría y provincia, contando
        // Mismo patrón que ElaboradorEstadisticasPorCategoria: filtrar solo por categoría con nombre
        Map<String, Map<String, Long>> cantHechosPorProvYCatPorNombre = hechos.stream()
                .filter(h -> h.getCategoria() != null && h.getCategoria().getNombre() != null)
                .filter(h -> h.getNombreProvincia() != null && !h.getNombreProvincia().isEmpty())
                .collect(Collectors.groupingBy(
                        h -> h.getCategoria().getNombre(),
                        Collectors.groupingBy(
                                Hecho::getNombreProvincia, 
                                Collectors.counting()
                        )
                ));
        
        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Hechos agrupados por categoría y provincia: " + cantHechosPorProvYCatPorNombre.size());
        cantHechosPorProvYCatPorNombre.forEach((catNombre, provMap) -> {
            System.out.println("   - Categoría: " + catNombre + " (" + provMap.size() + " provincias)");
            provMap.forEach((prov, cant) -> {
                System.out.println("     * " + prov + ": " + cant + " hechos");
            });
        });

        // Crear estadísticas solo para combinaciones que tienen hechos (igual que ElaboradorEstadisticasPorCategoria)
        List<EstadisticasHechosProvinciaCategorias> resultado = cantHechosPorProvYCatPorNombre.entrySet().stream()
                .flatMap(catEntry -> {
                    String nombreCategoria = catEntry.getKey();
                    Map<String, Long> provinciasMap = catEntry.getValue();
                    
                    // Buscar la categoría por nombre (más confiable que por ID)
                    Categoria categoria = categorias.stream()
                            .filter(c -> c.getNombre() != null && c.getNombre().equals(nombreCategoria))
                            .findFirst()
                            .orElse(null);
                    
                    if (categoria == null) {
                        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] ADVERTENCIA: No se encontró categoría con nombre: " + nombreCategoria);
                        return java.util.stream.Stream.<EstadisticasHechosProvinciaCategorias>empty();
                    }
                    
                    // Crear estadística para cada provincia de esta categoría
                    return provinciasMap.entrySet().stream()
                            .map(provEntry -> {
                                String nombreProvincia = provEntry.getKey();
                                Long cantidad = provEntry.getValue();
                                
                                System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Creando estadística - Categoría: " + 
                                        categoria.getNombre() + " (ID: " + categoria.getId() + "), Provincia: " + nombreProvincia + ", Cantidad: " + cantidad);
                                
                                return EstadisticasHechosProvinciaCategorias.builder()
                                        .categoria(categoria)
                                        .fechaElaboracion(fechaEstadistica)
                                        .nombreProvincia(nombreProvincia)
                                        .cantidadHechos(cantidad)
                                        .build();
                            });
                })
                .toList();
        
        System.out.println(" [ElaboradorEstadisticasHechosPorProvinciaCategoria] Estadísticas generadas: " + resultado.size());
        return resultado;
   }
}
