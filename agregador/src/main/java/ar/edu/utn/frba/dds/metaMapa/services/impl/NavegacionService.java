package ar.edu.utn.frba.dds.metaMapa.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryCriterio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.HechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioCurado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioSmoke;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;

@Service
public class NavegacionService implements INavegacionService {

    private final IColeccionRepository coleccionRepository;

    private final HechoConsensuadoRepository hechoConsensuadoRepository;

    public NavegacionService(IColeccionRepository coleccionRepository,
                             HechoConsensuadoRepository hechoConsensuadoRepository) {
        this.coleccionRepository = coleccionRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
    }

    @Override
    public Mono<List<HechoDTO>> findHechosIrrestrictos(String idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
    }

    @Override
    public Mono<List<HechoDTO>> buscarHechos(String handle) {
        Mono<CriterioDePertenencia> criterioMono;

        if (modo == ModoNavegacion.CURADO) {
            criterioMono = hechoConsensuadoRepository.findIdsByColeccion(handle)
                    .map(ids -> {
                        List<CriterioDePertenencia> nuevosCriterios = new ArrayList<>(criteriosActivos);
                        nuevosCriterios.add(new CriterioCurado(ids));
                        return nuevosCriterios.stream()
                                .reduce(new CriterioSmoke(), CriterioDePertenencia::and);
                    });
        } else {
            criterioMono = Mono.just(
                    criteriosActivos.stream()
                            .reduce(new CriterioSmoke(), CriterioDePertenencia::and)
            );
        }

        return criterioMono
                .flatMap(criterioFinal ->
                        coleccionRepository.findById(handle)
                                .map(coleccion -> criterioFinal.and(coleccion.getCriterioDePertenencia()))
                                .flatMap(criterio ->
                                        agregacionRepository.findHechosPerCollection(handle)
                                                .map(listaHechos ->
                                                        listaHechos.stream()
                                                                .filter(criterio::cumpleCriterio)
                                                                .map(HechoMapper::toDTO)
                                                                .collect(Collectors.toList())
                                                )
                                )
                );
    }

}


