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

        System.out.println(" [ElaboradorEstadisticasPorCategoria] Iniciando elaboración de estadísticas...");
        System.out.println(" [ElaboradorEstadisticasPorCategoria] Total hechos recibidos: " + hechos.size());
        System.out.println(" [ElaboradorEstadisticasPorCategoria] Total categorías recibidas: " + categorias.size());
        
        // Contar hechos por categoría - primero por ID, luego por nombre si no hay ID
        Map<String, Long> cantHechosPorCategoriaNombre = hechos.stream()
                .filter(h -> h.getCategoria() != null && h.getCategoria().getNombre() != null)
                .collect(Collectors.groupingBy(h -> h.getCategoria().getNombre(), Collectors.counting()));
        
        System.out.println(" [ElaboradorEstadisticasPorCategoria] Hechos agrupados por nombre de categoría: " + cantHechosPorCategoriaNombre.size());
        cantHechosPorCategoriaNombre.forEach((nombre, cantidad) -> {
            System.out.println("   - Categoría: " + nombre + " -> " + cantidad + " hechos");
        });

        // Crear estadísticas para categorías que tienen hechos
        List<EstadisticasHechosCategorias> resultado = cantHechosPorCategoriaNombre.entrySet().stream()
                .map(entry -> {
                    String nombreCategoria = entry.getKey();
                    Long cantidad = entry.getValue();
                    
                    // Buscar la categoría por nombre (más confiable que por ID)
                    Categoria categoria = categorias.stream()
                            .filter(c -> c.getNombre() != null && c.getNombre().equals(nombreCategoria))
                            .findFirst()
                            .orElse(null);
                    
                    if (categoria == null) {
                        System.out.println(" [ElaboradorEstadisticasPorCategoria] ADVERTENCIA: No se encontró categoría con nombre: " + nombreCategoria);
                        return null;
                    }
                    
                    System.out.println(" [ElaboradorEstadisticasPorCategoria] Creando estadística para categoría: " + categoria.getNombre() + " (ID: " + categoria.getId() + ") - Cantidad: " + cantidad);
                    
                    return EstadisticasHechosCategorias.builder()
                            .fechaElaboracion(fechaEstadistica)
                            .categoria(categoria)
                            .cantidadHechos(cantidad)
                            .build();
                })
                .filter(estadistica -> estadistica != null)
                .toList();
        
        System.out.println(" [ElaboradorEstadisticasPorCategoria] Estadísticas generadas: " + resultado.size());
        return resultado;
    }
}