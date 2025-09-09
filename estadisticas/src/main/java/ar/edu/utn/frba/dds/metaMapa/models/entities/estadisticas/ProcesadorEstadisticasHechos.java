package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.IGestor;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ProcesadorEstadisticasHechos {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;
    private GestorColecciones gestorColecciones;

    public ProcesadorEstadisticasHechos() {
        this.gestorHechos = new GestorHechos();
        this.gestorCategorias = new GestorCategorias();
        this.gestorColecciones = new GestorColecciones();
    }

    public List<IEstadistica> obtenerEstadisticas() {
        List<Hecho> hechos = gestorHechos.getHechos();
        List<Coleccion> colecciones = gestorColecciones.getColecciones();
        List<Categoria> categorias = gestorCategorias.getCategorias();
        return null;
    }

    // ToDo: reducir logica repetida y delegar a mas clases

    public List<EstadisticasHechosCategorias> calcularHechosPorCategoria(
            List<Hecho> hechos, List<Categoria> categorias
    ) {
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

    public List<EstadisticasHechosHoraCategorias> calcularHechosPorHoraYCategoria(
            List<Hecho> hechos, List<Categoria> categorias
    ) {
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

    public List<EstadisticasHechosProvinciaCategorias> calcularHechosPorProvinciaYCategoria(
            List<Hecho> hechos, List<Categoria> categorias
    ) {
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Set<String> provincias = hechos.stream()
                .map(Hecho::getNombreProvincia)
                .collect(Collectors.toSet());

        Map<Categoria, Map<String, Long>> cantHechosPorProvYCat = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria,
                        Collectors.groupingBy(Hecho::getNombreProvincia, Collectors.counting())));

        return categorias.stream()
                .flatMap(c -> provincias.stream()
                        .map(p -> {
                            long cantidad = cantHechosPorProvYCat
                                    .getOrDefault(c, Collections.emptyMap())
                                    .getOrDefault(p, 0L);

                            return EstadisticasHechosProvinciaCategorias.builder()
                                    .categoria(c)
                                    .fechaElaboracion(fechaEstadistica)
                                    .nombreProvincia(p)
                                    .cantidadHechos(cantidad)
                                    .build();
                        }))
                .toList();
    }

    public List<EstadisticasHechosProvinciasColecciones> calcularHechosPorProvinciaYColeccion(
            List<Hecho> hechos, List<Coleccion> colecciones
    ) {
        LocalDateTime fechaEstadistica = LocalDateTime.now();

        Set<String> provincias = hechos.stream()
                .map(Hecho::getNombreProvincia)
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
                        }))
                .toList();
    }

}