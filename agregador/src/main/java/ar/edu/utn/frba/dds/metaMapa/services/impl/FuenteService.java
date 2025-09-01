package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class FuenteService implements IFuenteService {
    private final IFuenteRepository fuenteRepository;
    private final IHechoRepository hechoRepository;

    public FuenteService(IFuenteRepository fuenteRepository,
                         IHechoRepository hechoRepository) {
        this.fuenteRepository = fuenteRepository;
        this.hechoRepository = new HechoRepository();
    }

    @Override
    public Mono<FuenteDTO> findByFuenteHashCode(FuenteHashCode f) {
        return this.fuenteRepository.findByFuenteHashCode(f)
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> sendDeletedHechoToDinamica(Long idHecho) {
        return this.hechoRepository.findById(idHecho)
                .flatMap(h -> this.findByFuenteHashCode(new FuenteHashCode(h.getOrigen(), h.getIdFuente())))
                .flatMap(f -> {
                    Fuente fuente = FuenteMapper.toDomain(f);
                    if (fuente.getTipoFuente() == OrigenHecho.DINAMICA) {
                        DinamicaAdapter adapter = (DinamicaAdapter) fuente.getAdapter();
                        return Mono.just(adapter.sendDeletedHecho(idHecho));
                    } else {
                        return Mono.empty(); // no hacemos nada, devolvemos Mono<Void>
                    }
                });
    }

    @Override
    public Mono<FuenteDTO> saveFuente(FuenteDTO f) {
        Fuente fuente = FuenteMapper.toDomain(f);
        System.out.println(fuente.getAdapter());
        return this.fuenteRepository.save(fuente)
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> deleteFuente(FuenteDTO f) {
        return null;
    }

    @Override
    public Mono<List<Fuente>> findAllFuentes() {
        return this.fuenteRepository.findAll()       // Mono<List<Fuente>>
                .flatMapMany(Flux::fromIterable)     // Flux<Fuente>
                .collectList();                      // Mono<List<FuenteDTO>>
    }

}
