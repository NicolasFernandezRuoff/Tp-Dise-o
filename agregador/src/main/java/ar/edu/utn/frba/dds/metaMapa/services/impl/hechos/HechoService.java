package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.personas.JpaContribuyenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;


@Service
public class HechoService implements IHechoService {
    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final INormalizacionService normalizacionService;
    private final JpaContribuyenteRepository contribuyenteRepository;
    private static final Logger logger = LoggerFactory.getLogger(HechoService.class);

    public HechoService(IHechoRepository hechoRepository,
                        IFuenteRepository fuenteRepository,
                        INormalizacionService normalizacionService,
                        JpaContribuyenteRepository contribuyenteRepository) {
        this.hechoRepository = hechoRepository;
        this.normalizacionService = normalizacionService;
        this.fuenteRepository = fuenteRepository;
        this.contribuyenteRepository = contribuyenteRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        logger.info("Guardando Hecho: {} - {}", hechoDTO.getIdHechoExterno(), hechoDTO.getOrigen());
        OrigenHecho origen = hechoDTO.getOrigen();
        Long idExterno = hechoDTO.getIdFuente();
        return this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                .doOnNext(c -> logger.info("Categoría normalizada: {}", c.getDescripcion()))
                .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                        .doOnNext(f -> System.out.println(" Fuente encontrada: ID=" + f.getId() + ", tipoFuente=" + f.getTipoFuente() + ", idExterno=" + f.getIdFuenteExterna()))
                        .switchIfEmpty(Mono.defer(() -> {
                            System.err.println(" Fuente NO encontrada con origen=" + origen + ", idExterno=" + idExterno);
                            return Mono.error(new FuenteNotFoundException(idExterno, origen));
                        }))
                        .doOnNext(f -> logger.info("Fuente encontrada: {}", f.getId()))
                        .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                        .flatMap(f ->
                                this.normalizacionService.normalizarUbiYFecha(hechoDTO, f, c)
                                        .doOnNext(h -> logger.info("Hecho normalizado: {}", h.getTitulo()))
                                        .switchIfEmpty(Mono.error(new HechoNotFoundException(hechoDTO.getIdHechoExterno())))
                                        .flatMap(this.hechoRepository::saveHecho)
                        ))
                .map(HechoMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Hecho guardado: {}", dto.getId()))
                .doOnError(error -> System.err.println(" Error guardando hecho en agregador: " + error.getMessage()));
    }

    @Override
    public Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs) {
        int cantHechos = hechoDTOs.size();
        logger.info("Guardando Hechos : {}", cantHechos);
        return Flux.fromIterable(hechoDTOs)
                .flatMap(hechoDTO -> {
                    OrigenHecho origen = hechoDTO.getOrigen();
                    Long idExterno = hechoDTO.getIdFuente();
                    return this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                            .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                            .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                                    .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                                    .flatMap(f -> this.normalizacionService.normalizarUbiYFecha(hechoDTO, f, c))
                            );
                })
                .collectList()
                .flatMapMany(listaNormalizados ->
                        this.hechoRepository.saveAll(listaNormalizados)
                                .collectList()
                                .doOnNext(listaGuardados ->
                                        logger.info("Hechos guardados exitosamente: {}", listaGuardados.size())
                                )
                                .flatMapMany(Flux::fromIterable)
                )
                .map(HechoMapper::toDTO);
    }


    @Override
    public Mono<List<HechoOutputDTO>> findAll() {
        return this.hechoRepository.findAll()
                .map(lista -> lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList()
                        );
    }

    @Override
    public Mono<List<HechoOutputDTO>> findByContribuyenteEmail(String email) {
        System.out.println("========================================");
        System.out.println("=== [AGREGADOR SERVICE] findByContribuyenteEmail ===");
        System.out.println("========================================");
        System.out.println("  - Email recibido: '" + email + "'");

        if (email == null || email.trim().isEmpty()) {
            System.err.println("  - ERROR: Email es null o vacío");
            return Mono.just(List.<HechoOutputDTO>of());
        }

        // Buscar contribuyente por email
        return Mono.fromCallable(() -> {
            String emailNormalizado = email.toLowerCase().trim();
            System.out.println("  - Email normalizado: '" + emailNormalizado + "'");
            System.out.println("  - Buscando en contribuyenteRepository...");

            Optional<ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente> contribuyenteOpt =
                contribuyenteRepository.findByEmail(emailNormalizado);

            System.out.println("  - Resultado de búsqueda: " + (contribuyenteOpt.isPresent() ? "ENCONTRADO" : "NO ENCONTRADO"));

            return contribuyenteOpt;
        })
        .subscribeOn(Schedulers.boundedElastic())
        .flatMap(contribuyenteOpt -> {
            if (contribuyenteOpt.isEmpty()) {
                System.err.println("========================================");
                System.err.println("  - WARNING: Contribuyente NO encontrado");
                System.err.println("  - Email buscado: " + email);
                System.err.println("  - CAUSA PROBABLE: El usuario existe en auth-sso pero NO en el agregador");
                System.err.println("  - SOLUCIÓN: Sincronizar usuarios entre auth-sso y agregador");
                System.err.println("========================================");
                return Mono.just(List.<HechoOutputDTO>of());
            }

            ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente contribuyente = contribuyenteOpt.get();
            System.out.println("  - Contribuyente encontrado:");
            System.out.println("    * ID: " + contribuyente.getContr_id());
            System.out.println("    * Email: " + contribuyente.getEmail());
            System.out.println("    * Nombre: " + contribuyente.getNombre());
            System.out.println("    * Apellido: " + contribuyente.getApellido());

            // Crear specification para filtrar por contribuyente y no eliminados
            Specification<ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho> spec =
                HechoSpecsHelper.hasContribuyente(contribuyente)
                    .and(HechoSpecsHelper.isNotEliminado());

            System.out.println("  - Buscando hechos en el repositorio...");

            // Buscar hechos con el filtro
            return this.hechoRepository.findAll(spec)
                    .map(lista -> {
                        System.out.println("  - Hechos encontrados: " + lista.size());
                        if (lista.isEmpty()) {
                            System.out.println("  - El contribuyente no tiene hechos registrados aún");
                        } else {
                            System.out.println("  - Listado de hechos:");
                            lista.forEach(h -> System.out.println("    * ID: " + h.getId() + ", Título: " + h.getTitulo()));
                        }
                        System.out.println("========================================");
                        return lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList();
                    })
                    .doOnError(error -> {
                        System.err.println("========================================");
                        System.err.println("  - ERROR al buscar hechos en BD");
                        System.err.println("  - Mensaje: " + error.getMessage());
                        System.err.println("========================================");
                        error.printStackTrace();
                    });
        })
        .doOnError(error -> {
            System.err.println("========================================");
            System.err.println("  - ERROR GENERAL en findByContribuyenteEmail");
            System.err.println("  - Mensaje: " + error.getMessage());
            System.err.println("  - Tipo: " + error.getClass().getName());
            System.err.println("========================================");
            error.printStackTrace();
        });
    }

    @Override
    public Mono<List<HechoOutputDTO>> findByContribuyenteId(Long idContribuyente) {
        System.out.println("=== [AGREGADOR SERVICE] Buscando hechos por ID de contribuyente ===");
        System.out.println("  - ID del contribuyente: " + idContribuyente);

        // Crear specification para filtrar por ID de contribuyente y no eliminados
        Specification<ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho> spec =
            HechoSpecsHelper.hasContribuyenteId(idContribuyente)
                .and(HechoSpecsHelper.isNotEliminado());

        // Buscar hechos con el filtro
        return this.hechoRepository.findAll(spec)
                .map(lista -> {
                    System.out.println("  - Hechos encontrados: " + lista.size());
                    return lista.stream()
                            .map(HechoMapper::toDTO)
                            .toList();
                });
    }
}
