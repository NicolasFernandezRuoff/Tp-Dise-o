package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class FuenteService implements IFuenteService {
    private IFuenteRepository fuenteRepository;

    public FuenteService(IFuenteRepository fuenteRepository) {
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public Mono<Fuente> findByFuenteHashCode(FuenteHashCode f) {
        return this.fuenteRepository.findByFuenteHashCode(f);
    }

    @Override
    public Mono<Void> sendDeletedHechoToDinamica(FuenteHashCode fHash) {
        return this.findByFuenteHashCode(fHash)
                .flatMap(fuente -> {
                    if (fuente.getTipoFuente() == OrigenHecho.DINAMICA) {
                        DinamicaAdapter adapter = (DinamicaAdapter) fuente.getAdapter();
                        return Mono.just(adapter.sendDeletedHecho(fHash.getIdFuente()));
                    } else {
                        return Mono.empty(); // no hacemos nada, devolvemos Mono<Void>
                    }
                });
    }


    @Override
    public Mono<Fuente> saveFuente(FuenteDTO f) {
        return null;
    }

    @Override
    public Mono<Fuente> deleteFuente(FuenteDTO f) {
        return null;
    }
}
