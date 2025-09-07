package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class HechoService implements IHechoService {

    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;

    public HechoService(IHechoRepository hechoRepository,
                        IFuenteRepository fuenteRepository) {
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        OrigenHecho origen = hechoDTO.getFuenteDTO().getOrigenHecho();
        Long idExterno = hechoDTO.getFuenteDTO().getIdExterno();
        return this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(idExterno, origen)
                .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                .flatMap(f -> this.hechoRepository.saveHecho(
                        HechoMapper.toDomain(hechoDTO, f)))
                .map(HechoMapper::toDTO);
    }

    @Override
    public Mono<List<HechoOutputDTO>> findAll(){
        return this.hechoRepository.findAll()
                .map(lista -> lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList()
                        );
    }

    @Override
    public Flux<HechoOutputDTO> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        return this.hechoRepository.findHechosByFuente(idFuente, origen)
                .flatMapMany(Flux::fromIterable)
                .filter(h -> !h.isEliminado())
                .map(HechoMapper::toDTO);

    }

    @Override
    public Mono<Hecho> findById(Long id) {
        return this.hechoRepository.findById(id)
                .filter(hecho -> !hecho.isEliminado());
    }


}
