package ar.edu.utn.frba.dds.metaMapa.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioCurado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioSmoke;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;

@Service
public class NavegacionService implements INavegacionService {

    private final IColeccionRepository coleccionRepository;
    private final IAgregacionRepository agregacionRepository;
    private final List<CriterioDePertenencia> criteriosActivos = new ArrayList<>();

    public NavegacionService(IColeccionRepository coleccionRepository, IAgregacionRepository agregacionRepository) {
        this.coleccionRepository = coleccionRepository;
        this.agregacionRepository = agregacionRepository;
    }

    @Override
    public Mono<Void> activarCurado() {
        criteriosActivos.add(new CriterioCurado());
        return Mono.empty();
    }

    @Override
    public Mono<Void> desactivarCurado() {
        criteriosActivos.removeIf(c -> c.getClass().equals(CriterioCurado.class));
        return Mono.empty();
    }

    @Override
    public Mono<List<HechoDTO>> buscarHechos(String handle) {
        CriterioDePertenencia criterioFinal = criteriosActivos
            .stream()
            .reduce(new CriterioSmoke(), CriterioDePertenencia::and); 

        return coleccionRepository.findById(handle)
                .map(coleccion -> criterioFinal.and(coleccion.getCriterioDePertenencia()))
                .flatMap(criterio ->
                        agregacionRepository.findHechosPerCollection(handle)
                                .map(listaHechos ->
                                        listaHechos.stream()
                                                .filter(criterio::cumpleCriterio)
                                                .map(this::hechoToDTO)
                                                .collect(Collectors.toList())
                                )
                );
    }

}


