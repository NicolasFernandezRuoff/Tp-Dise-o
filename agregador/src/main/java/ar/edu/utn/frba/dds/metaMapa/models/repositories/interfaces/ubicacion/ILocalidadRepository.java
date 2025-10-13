package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ILocalidadRepository {
    Flux<Localidad> saveAll(List<Localidad> localidades);
    Flux<Localidad> findAll();
    Mono<Localidad> findByNombre(String nombre);
    Mono<Localidad> findByNombreAndMunicipio(String nombre, Municipio municipio);
    Mono<Localidad> save(Localidad localidad);
}