package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import org.springframework.data.jpa.domain.Specification;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IMunicipioRepository {
    Flux<Municipio> saveAll(List<Municipio> municipios);
    Flux<Municipio> findAll();
    Flux<Municipio> findAllWithoutDesconocido(Specification<Municipio> spec);
    Mono<Municipio> findByNombre(String nombre);
    Mono<Municipio> findByNombreAndProvincia(String nombre, Provincia provincia);
    Mono<Municipio> save(Municipio municipio);
    Flux<Municipio> findAllByNombreAndProvincia(String nombre, Provincia provincia);
}