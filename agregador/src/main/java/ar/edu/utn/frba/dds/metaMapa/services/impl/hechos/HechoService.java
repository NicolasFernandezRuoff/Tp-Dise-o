package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class HechoService implements IHechoService {

    private final IHechoRepository hechoRepository;
    private final List<INormalizadorHecho> normalizadores;

    public HechoService(IHechoRepository hechoRepository, List<INormalizadorHecho> normalizadores) {
        this.hechoRepository = hechoRepository;
        this.normalizadores = normalizadores;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
        
        // Aplicar normalización antes de guardar
        Hecho hechoNormalizado = normalizarHecho(hechoNuevo);
        
        return hechoRepository.saveHecho(hechoNormalizado)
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

    /**
     * Normaliza un hecho aplicando todos los normalizadores disponibles.
     */
    private Hecho normalizarHecho(Hecho hecho) {
        if (hecho == null) {
            return null;
        }
        
        Hecho hechoNormalizado = hecho;
        
        for (INormalizadorHecho normalizador : normalizadores) {
            try {
                hechoNormalizado = normalizador.normalizar(hechoNormalizado);
            } catch (Exception e) {
                // Log del error pero continuar con otros normalizadores
                System.err.println("Error al normalizar hecho con " + 
                                 normalizador.getClass().getSimpleName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        return hechoNormalizado;
    }

    /**
     * Guarda múltiples hechos aplicando normalización a cada uno.
     */
    public Flux<HechoDTO> saveHechos(List<HechoDTO> hechos) {
        if (hechos == null || hechos.isEmpty()) {
            return Flux.empty();
        }

        return Flux.fromIterable(hechos)
                .flatMap(this::saveHecho);

    @Override
    public Mono<Hecho> findById(Long id) {
        return this.hechoRepository.findById(id)
                .filter(hecho -> !hecho.isEliminado());
    }


}
