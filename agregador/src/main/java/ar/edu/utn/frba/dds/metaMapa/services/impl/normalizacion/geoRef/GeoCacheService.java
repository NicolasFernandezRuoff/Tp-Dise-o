package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class GeoCacheService {
    private static final Logger logger = LoggerFactory.getLogger(GeoCacheService.class);

    private final Cache<String, Mono<Localidad>> localidadCache;
    private final Cache<String, Mono<Municipio>> municipioCache;
    private final Cache<String, Mono<Provincia>> provinciaCache;

    public GeoCacheService() {
        this.localidadCache = Caffeine.newBuilder()
                .maximumSize(2_000)
                .expireAfterWrite(Duration.ofHours(24))
                .build();

        this.municipioCache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofHours(24))
                .build();

        this.provinciaCache = Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(Duration.ofHours(24))
                .build();
    }

    public Mono<Localidad> getLocalidad(String nombre, Municipio municipio) {
        String key = String.format("localidad:%s:municipio:%d",
                nombre.toLowerCase(), municipio.getId());
        return localidadCache.get(key, k -> {
            logger.debug("[GeoCacheService] Cache miss para localidad: {}", key);
            return Mono.just(Localidad.builder()
                            .nombre(nombre)
                            .municipio(municipio)
                            .build())
                    .cache();
        });
    }

    public Mono<Municipio> getMunicipio(String nombre, Provincia provincia) {
        String key = String.format("municipio:%s:provincia:%d",
                nombre.toLowerCase(), provincia.getId());
        return municipioCache.get(key, k -> {
            logger.debug("[GeoCacheService] Cache miss para municipio: {}", key);
            return Mono.just(Municipio.builder()
                            .nombre(nombre)
                            .provincia(provincia)
                            .build())
                    .cache();
        });
    }

    public Mono<Provincia> getProvincia(String nombre, Pais pais) {
        String key = String.format("provincia:%s:pais:%d",
                nombre.toLowerCase(), pais.getId());
        return provinciaCache.get(key, k -> {
            logger.debug("[GeoCacheService] Cache miss para provincia: {}", key);
            return Mono.just(Provincia.builder()
                            .nombre(nombre)
                            .pais(pais)
                            .build())
                    .cache();
        });
    }

    // Métodos para actualizar cache con entidades persistidas
    public void actualizarLocalidadEnCache(Localidad localidad) {
        if (localidad.getId() != null) {
            String key = String.format("localidad:%s:municipio:%d",
                    localidad.getNombre().toLowerCase(), localidad.getMunicipio().getId());
            localidadCache.put(key, Mono.just(localidad));
            logger.debug("[GeoCacheService] Actualizada localidad en cache: {}", key);
        }
    }

    public void actualizarMunicipioEnCache(Municipio municipio) {
        if (municipio.getId() != null) {
            String key = String.format("municipio:%s:provincia:%d",
                    municipio.getNombre().toLowerCase(), municipio.getProvincia().getId());
            municipioCache.put(key, Mono.just(municipio));
            logger.debug("[GeoCacheService] Actualizado municipio en cache: {}", key);
        }
    }

    public void actualizarProvinciaEnCache(Provincia provincia) {
        if (provincia.getId() != null) {
            String key = String.format("provincia:%s:pais:%d",
                    provincia.getNombre().toLowerCase(), provincia.getPais().getId());
            provinciaCache.put(key, Mono.just(provincia));
            logger.debug("[GeoCacheService] Actualizada provincia en cache: {}", key);
        }
    }
}