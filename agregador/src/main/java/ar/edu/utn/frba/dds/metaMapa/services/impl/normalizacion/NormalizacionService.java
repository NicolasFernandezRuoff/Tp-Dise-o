package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class NormalizacionService implements INormalizacionService {
    private final DateNormalizer dateNormalizer;
    private final CategorySearchService categorySearchService;
    private final GeorefAdapter georefAdapter;

    public NormalizacionService(DateNormalizer dateNormalizer,
                                CategorySearchService categorySearchService,
                                GeorefAdapter georefAdapter) {
        this.dateNormalizer = dateNormalizer;
        this.categorySearchService = categorySearchService;
        this.georefAdapter = georefAdapter;
    }

    @Override
    public Mono<Hecho> normalizarUbiYFecha(HechoInputDTO hechoInput, Fuente fuente, Categoria categoria) {

        Hecho hechoInicial = HechoMapper.toDomain(hechoInput, fuente, categoria);

        // Ubicacion completa dada por latitud y longitud
        Mono<Ubicacion> ubicacionMono = Mono.justOrEmpty(hechoInput.getUbicacion())
                .flatMap(originalUbicacion ->
                        georefAdapter.locationNormalizer(originalUbicacion)
                                .defaultIfEmpty(originalUbicacion)
                );

        // Se setean los valores normalizados
        Mono<Hecho> hechoConCategoria = categoriaMono
                .map(cat -> {
                    hechoInicial.setCategoria(cat);
                    return hechoInicial;
                })
                .defaultIfEmpty(hechoInicial);

        Mono<Hecho> hechoConUbicacion = hechoConCategoria.flatMap(hecho ->
                ubicacionMono
                        .map(ubicacion -> {
                            hecho.setUbicacion(ubicacion);
                            return hecho;
                        })
                        .defaultIfEmpty(hecho)
        );

        // Normalizar formato de fecha
        return hechoConUbicacion.map(hecho -> {
            if (hecho.getFechaAcontecimiento() != null) {
                LocalDateTime fechaNormalizada =
                        dateNormalizer.normalizeDateTime(hecho.getFechaAcontecimiento().toString());
                hecho.setFechaAcontecimiento(fechaNormalizada);
            }
            return hecho;
        });
    }

    @Override
    public Mono<Categoria> normalizarCategoria(String nombreCategoria) {
        return this.categorySearchService.searchCategory(nombreCategoria)
                .map(CategoriaMapper::toDomain);
    }
}
