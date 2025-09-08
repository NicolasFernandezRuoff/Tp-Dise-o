package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Setter
@Getter
public class ProcesadorEstadisticasHechos {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;
    private GestorColecciones gestorColecciones;

    public ProcesadorEstadisticasHechos(GestorHechos gestorHechos,
                                        GestorCategorias gestorCategorias,
                                        GestorColecciones gestorColecciones) {
        this.gestorHechos = gestorHechos;
        this.gestorCategorias = gestorCategorias;
        this.gestorColecciones = gestorColecciones;
    }
    
    // ToDo: delegar a otras clases!!!

    public List<EstadisticasHechosCategorias> crearEstadisticasDeHechosSegunCategoria() {
        List<Hecho> hechos = gestorHechos.getHechos();
        List<Categoria> categorias = gestorCategorias.getCategorias();

        // Agrupar hechos por categoría :D
        Map<Categoria, Long> hechosPorCategoria = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria, Collectors.counting()));

        return categorias.stream()
                .map(categoria -> { // Si hay alguna categoria que no tiene ningun hecho asignado, asignamos 0
                    long cantidad = hechosPorCategoria.getOrDefault(categoria, 0L);
                    return EstadisticasHechosCategorias.builder()
                            .nombreCategoria(categoria.getNombre())
                            .cantidadHechos(cantidad)
                            .fechaElaboracion(LocalDateTime.now())
                            .build();
                })
                .toList();
    }

    public List<EstadisticasHechosHoraCategorias> crearEstadisticasDeHechosPorHoraYCategoria() {
        List<Hecho> hechos = gestorHechos.getHechos();
        List<Categoria> categorias = gestorCategorias.getCategorias();

        Map<Categoria, Map<Integer, Long>> hechosPorCategoriaYHora = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getCategoria,
                        Collectors.groupingBy(Hecho::getHora, Collectors.counting())));

        return categorias.stream()
                .flatMap(categoria -> {
                    Map<Integer, Long> hechosPorHora = hechosPorCategoriaYHora.getOrDefault(categoria, Map.of());
                    return IntStream.range(0, 24) // Genero incluso para las horas que no están
                            .mapToObj(hora -> EstadisticasHechosHoraCategorias.builder()
                                    .nombreCategoria(categoria.getNombre())
                                    .hora(hora)
                                    .cantidadHechos(hechosPorHora.getOrDefault(hora, 0L))
                                    .fechaElaboracion(LocalDateTime.now())
                                    .build()
                            );
                })
                .toList();
    }

    public List<EstadisticasHechosProvinciasColecciones> crearEstadisticasDeHechosPorProvinciaYColecciones() {
        // ToDo
        return List.of();
    }

}
