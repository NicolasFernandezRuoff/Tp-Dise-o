package ar.edu.utn.frba.dds.metaMapa.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioCurado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioSmoke;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.repository.impl.ColeccionRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.INavegacionService;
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

        //TODO: Falta agregar a dominio las fuentes de la colección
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

    private HechoDTO hechoToDTO(Hecho hecho) {
        return HechoDTO.builder()
            .idHecho(hecho.getId())
            .idFuente(hecho.getIdFuente())
            .descripcion(hecho.getDescripcion())
            .titulo(hecho.getTitulo())
            .categoria(hecho.getCategoria())
            .etiquetas(hecho.getEtiquetas())
            .multimedia(hecho.getMultimedia())
            .ubicacion(hecho.getUbicacion())
            .origen(hecho.getOrigen())
            .fechaAcontecimiento(hecho.getFechaAcontecimiento())
            .fechaAlta(hecho.getFechaAlta())
            .eliminado(hecho.isEliminado())
            .consensuado(hecho.isConsensuado())
            .build();
    }
}


