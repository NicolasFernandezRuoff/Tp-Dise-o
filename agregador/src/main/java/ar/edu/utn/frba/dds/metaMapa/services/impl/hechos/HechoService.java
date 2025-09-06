package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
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

    public HechoService(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
        return hechoRepository.saveHecho(hechoNuevo)
                .map(HechoMapper::toDTO);
    }

    @Override
    public Mono<List<HechoDTO>> findAll(){
        return this.hechoRepository.findAll()
                .map(lista -> lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList()
                        );
    }

    @Override
    public Flux<HechoDTO> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        return this.hechoRepository.findHechosByFuente(idFuente, origen)
                .flatMapMany(Flux::fromIterable)
                .filter(h -> !h.isEliminado())
                .map(HechoMapper::toDTO);

    }

    @Override
    public Mono<Hecho> findHechoByHechoKey(HechoHashCode hechoKey) {
        return this.hechoRepository.findByHechoKey(hechoKey)
                .filter(hecho -> !hecho.isEliminado());
    }

    @Override
    public Mono<Hecho> findById(Long id) {
        return this.hechoRepository.findById(id)
                .filter(hecho -> !hecho.isEliminado());
    }


}
