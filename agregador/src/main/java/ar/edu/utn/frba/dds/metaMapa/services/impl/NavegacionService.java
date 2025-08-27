package ar.edu.utn.frba.dds.metaMapa.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.HechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosConsensuadosService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import lombok.Getter;
import lombok.Setter;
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
    private final IAgregacionRepository agregacionRepository;

    private final List<CriterioDePertenencia> criteriosActivos = new ArrayList<>();
    private final HechoConsensuadoRepository hechoConsensuadoRepository;
    private ModoNavegacion modo = ModoNavegacion.IRRESTRICTO;

    public NavegacionService(IColeccionRepository coleccionRepository, IAgregacionRepository agregacionRepository, HechoConsensuadoRepository hechoConsensuadoRepository) {
        this.coleccionRepository = coleccionRepository;
        this.agregacionRepository = agregacionRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<Void> activarCurado() {
        modo = ModoNavegacion.CURADO;
        return Mono.empty();
    }
    @Override
    public Mono<Void> desactivarCurado() {
        modo = ModoNavegacion.IRRESTRICTO;
        criteriosActivos.removeIf(c -> c.getClass().equals(CriterioCurado.class));
        return Mono.empty();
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


