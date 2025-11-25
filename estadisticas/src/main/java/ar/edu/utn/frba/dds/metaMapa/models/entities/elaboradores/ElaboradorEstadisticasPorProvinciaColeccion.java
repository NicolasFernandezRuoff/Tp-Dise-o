package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ElaboradorEstadisticasPorProvinciaColeccion {

    public List<EstadisticasHechosProvinciasColecciones> elaborarEstadisticas(List<Coleccion> colecciones, List<Hecho> hechos, List<Categoria> categorias){
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Set<String> provincias = hechos.stream()
                .map(Hecho::getNombreProvincia)
                .filter(p -> p != null)
                .collect(Collectors.toSet());

        // Para cada coleccion hacemos que la misma se transforme en un mapa de mapa
        return colecciones.stream()
                .flatMap(c -> provincias.stream()
                        .map(p -> {
                            long cantidad = hechos.stream()
                                    .filter(h -> h.getFuente() != null &&
                                            c.getFuentes().stream()
                                                    .anyMatch(f -> f.getId().equals(h.getFuente().getId())))
                                    .filter(h -> h.getNombreProvincia().equals(p))
                                    .count();

                            return EstadisticasHechosProvinciasColecciones.builder()
                                    .coleccion(c)
                                    .nombreProvincia(p)
                                    .cantidadHechos(cantidad)
                                    .fechaElaboracion(fechaEstadistica)
                                    .build();
                        })
                )
                .filter(est -> est.getCantidadHechos() > 0) // Filtrar solo estadísticas con datos reales
                .toList();
    }

}
