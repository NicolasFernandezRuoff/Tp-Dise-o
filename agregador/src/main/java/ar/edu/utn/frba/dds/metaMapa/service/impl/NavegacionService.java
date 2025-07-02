package ar.edu.utn.frba.dds.metaMapa.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;

@Service
public class NavegacionService implements INavegacionService {

    private final IColeccionRepository coleccionRepository;
    private final List<CriterioDePertenencia> criteriosActivos = new ArrayList<>();

    public NavegacionService(IColeccionRepository coleccionRepository) {
        this.coleccionRepository = coleccionRepository;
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
        return Mono.just(
            coleccionRepository.findById(handle)
                .flatMap(coleccion -> coleccion.getFuentes())
                .flatMapMany(fuente -> fuente.getHechos())
                .filter(hecho -> criterioFinal.and(coleccion.getCriterioDePertenencia()).cumpleCriterio(hecho))
                .map(this::hechoToDTO)
                .collect(Collectors.toList())        
        );
    }

    @Override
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


