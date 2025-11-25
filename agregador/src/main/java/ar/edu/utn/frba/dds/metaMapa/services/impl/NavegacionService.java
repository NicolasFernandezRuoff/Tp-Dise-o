package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryFiltros;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class NavegacionService implements INavegacionService {
    private final HechosProvider hechosProvider;
    private final IColeccionRepository coleccionRepository;

    public NavegacionService(HechosProvider hechosProvider,
                             IColeccionRepository coleccionRepository) {
        this.hechosProvider = hechosProvider;
        this.coleccionRepository = coleccionRepository;
    }

    @Override
    public Flux<HechoOutputDTO> findHechosConsensuados(Long idColeccion, FiltrosDTO filtros) {
        Specification<Hecho> specs = FactoryFiltros.crearFiltro(filtros);

        return this.hechosProvider.findHechosConsensuados(idColeccion, specs)
                .map(HechoMapper::toDTO);
    }

    @Override
    public Flux<HechoOutputDTO> findHechosIrrestrictos(Long idColeccion, FiltrosDTO filtros) {
        Specification<Hecho> specs = FactoryFiltros.crearFiltro(filtros);

        return this.coleccionRepository.findByIdWithCriterios(idColeccion)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
                .flatMapMany(c -> {

                    // Validar que la colección tenga fuentes
                    if (c.getFuentes() == null || c.getFuentes().isEmpty()) {
                        System.out.println("[NavegacionService] Colección " + idColeccion + " no tiene fuentes asociadas");
                        return Flux.empty(); // 🔥 CORRECTO
                    }

                    System.out.println("[Agregación.NavegacionService] Buscando hechos irrestrictos para colección " + idColeccion +
                            " con " + c.getFuentes().size() + " fuentes");

                    return this.hechosProvider.findAllHechos(c, specs)
                            .filter(c::hechoCumpleCriterio)
                            .map(HechoMapper::toDTO)
                            .doOnNext(dto -> System.out.println("[NavegacionService] DTO encontrado: " + dto))
                            .doOnError(error -> System.err.println("[NavegacionService] Error al buscar hechos irrestrictos: " +
                                    error.getMessage()));
                });
    }

    @Override
    public Mono<HechoOutputDTO> findHechoById(Long idHecho) {
        return hechosProvider.findHechoById(idHecho);
    }
}


