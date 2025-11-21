package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.DateCannotBeNullException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.UbicacionCannotBeNullException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.personas.JpaContribuyenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.port.impl.WebClientAuthSSOAdapter;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class NormalizacionService implements INormalizacionService {
    private final DateNormalizer dateNormalizer;
    private final CategorySearchService categorySearchService;
    private final UbicacionNormalizer ubicacionNormalizer;
    private final WebClientAuthSSOAdapter authSSOAdapter;
    private final JpaContribuyenteRepository contribuyenteRepository;

    public NormalizacionService(DateNormalizer dateNormalizer,
                                CategorySearchService categorySearchService,
                                UbicacionNormalizer ubicacionNormalizer,
                                WebClientAuthSSOAdapter authSSOAdapter,
                                JpaContribuyenteRepository contribuyenteRepository) {
        this.dateNormalizer = dateNormalizer;
        this.categorySearchService = categorySearchService;
        this.ubicacionNormalizer = ubicacionNormalizer;
        this.authSSOAdapter = authSSOAdapter;
        this.contribuyenteRepository = contribuyenteRepository;
    }

    @Override
    public Mono<Hecho> normalizarUbiYFecha(HechoInputDTO hechoInput, Fuente fuente, Categoria categoria) {
        // System.out.println("Nombre post normalizar" + categoria.getDescripcion());
        Hecho hechoInicial = Hecho.builder()
                .descripcion(hechoInput.getDescripcion())
                .titulo(hechoInput.getTitulo())
                .etiquetas(hechoInput.getEtiquetas())
                .multimedia(hechoInput.getMultimedia()) //todo ir a buscar el contribuyente al nuevo modulo e inyectarlo a esta funcion
                .fechaAlta(LocalDateTime.now())
                .categoria(categoria)
                .fuente(fuente)
                .build();

        // Normalizamos fecha
        if(hechoInput.getFechaAcontecimiento() == null)
            return Mono.error(new DateCannotBeNullException(hechoInput.getIdHechoExterno(), hechoInicial.getFuente().getTipoFuente()));
        hechoInicial.setFechaAcontecimiento(dateNormalizer.normalizeFactDate(hechoInput.getFechaAcontecimiento()));

        // Normalizamos ubicación
        if(hechoInput.getUbicacion() == null)
            return Mono.error(new UbicacionCannotBeNullException(hechoInput.getIdHechoExterno(), hechoInicial.getFuente().getTipoFuente()));
        
        // Buscar o crear contribuyente usando email (como hace dinamica) o ID como fallback
        final Mono<Contribuyente> contribuyenteMono;
        
        // Priorizar email sobre ID (igual que dinamica)
        String emailContribuyente = hechoInput.getEmailContribuyente();
        if (emailContribuyente != null && !emailContribuyente.trim().isEmpty()) {
            // Usar email para buscar en auth-sso (igual que dinamica)
            contribuyenteMono = authSSOAdapter.obtenerUsuarioPorEmail(emailContribuyente.trim().toLowerCase())
                    .flatMap((UserRegisterOutputDTO usuarioAuthSSO) -> {
                        // Buscar contribuyente existente por email
                        return Mono.fromCallable(() -> {
                            Optional<Contribuyente> opt = contribuyenteRepository.findByEmail(usuarioAuthSSO.getEmail());
                            return opt;
                        })
                                .subscribeOn(Schedulers.boundedElastic())
                                .flatMap((Optional<Contribuyente> contribuyenteOpt) -> {
                                    if (contribuyenteOpt.isPresent()) {
                                        // Actualizar esAdmin (sincronizar rol desde auth-sso)
                                        Contribuyente contribuyente = contribuyenteOpt.get();
                                        contribuyente.setEsAdmin(usuarioAuthSSO.getRol() != null && 
                                                               usuarioAuthSSO.getRol().equalsIgnoreCase("ADMIN"));
                                        return Mono.fromCallable(() -> contribuyenteRepository.save(contribuyente))
                                                .subscribeOn(Schedulers.boundedElastic());
                                    } else {
                                        // Crear nuevo contribuyente
                                        Contribuyente nuevoContribuyente = Contribuyente.builder()
                                                .contr_id(usuarioAuthSSO.getId()) // CRÍTICO: usar el ID de auth-sso
                                                .nombre(usuarioAuthSSO.getNombre())
                                                .apellido(usuarioAuthSSO.getApellido())
                                                .email(usuarioAuthSSO.getEmail())
                                                .esAdmin(usuarioAuthSSO.getRol() != null && 
                                                        usuarioAuthSSO.getRol().equalsIgnoreCase("ADMIN"))
                                                .build();
                                        return Mono.fromCallable(() -> contribuyenteRepository.save(nuevoContribuyente))
                                                .subscribeOn(Schedulers.boundedElastic());
                                    }
                                })
                                .doOnSuccess(c -> System.out.println(" Contribuyente obtenido/creado por email: " + c.getEmail() + " (ID: " + c.getContr_id() + ")"));
                    })
                    .onErrorResume(error -> {
                        System.err.println(" Error al obtener/crear contribuyente desde auth-sso por email: " + error.getMessage());
                        // Si falla, continuar sin contribuyente (hecho anónimo)
                        return Mono.empty();
                    });
        } else if (hechoInput.getIdContribuyente() != null) {
            // Fallback: usar ID si no hay email
            contribuyenteMono = authSSOAdapter.obtenerUsuarioPorId(hechoInput.getIdContribuyente())
                    .flatMap((UserRegisterOutputDTO usuarioAuthSSO) -> {
                        // Buscar contribuyente existente por email
                        return Mono.fromCallable(() -> {
                            Optional<Contribuyente> opt = contribuyenteRepository.findByEmail(usuarioAuthSSO.getEmail());
                            return opt;
                        })
                                .subscribeOn(Schedulers.boundedElastic())
                                .flatMap((Optional<Contribuyente> contribuyenteOpt) -> {
                                    if (contribuyenteOpt.isPresent()) {
                                        // Actualizar esAdmin (sincronizar rol desde auth-sso)
                                        Contribuyente contribuyente = contribuyenteOpt.get();
                                        contribuyente.setEsAdmin(usuarioAuthSSO.getRol() != null && 
                                                               usuarioAuthSSO.getRol().equalsIgnoreCase("ADMIN"));
                                        return Mono.fromCallable(() -> contribuyenteRepository.save(contribuyente))
                                                .subscribeOn(Schedulers.boundedElastic());
                                    } else {
                                        // Crear nuevo contribuyente
                                        Contribuyente nuevoContribuyente = Contribuyente.builder()
                                                .contr_id(usuarioAuthSSO.getId()) // CRÍTICO: usar el ID de auth-sso
                                                .nombre(usuarioAuthSSO.getNombre())
                                                .apellido(usuarioAuthSSO.getApellido())
                                                .email(usuarioAuthSSO.getEmail())
                                                .esAdmin(usuarioAuthSSO.getRol() != null && 
                                                        usuarioAuthSSO.getRol().equalsIgnoreCase("ADMIN"))
                                                .build();
                                        return Mono.fromCallable(() -> contribuyenteRepository.save(nuevoContribuyente))
                                                .subscribeOn(Schedulers.boundedElastic());
                                    }
                                })
                                .doOnSuccess(c -> System.out.println(" Contribuyente obtenido/creado por ID: " + c.getEmail() + " (ID: " + c.getContr_id() + ")"));
                    })
                    .onErrorResume(error -> {
                        System.err.println(" Error al obtener/crear contribuyente desde auth-sso por ID: " + error.getMessage());
                        // Si falla, continuar sin contribuyente (hecho anónimo)
                        return Mono.empty();
                    });
        } else {
            // No hay email ni ID, hecho anónimo
            contribuyenteMono = Mono.empty();
        }
        
        return this.ubicacionNormalizer.normalizarUbicacion(hechoInput)
                .flatMap(u -> {
                    hechoInicial.setUbicacion(u);
                    return contribuyenteMono.map(contribuyente -> {
                        hechoInicial.setContribuyente(contribuyente);
                        return hechoInicial;
                    }).defaultIfEmpty(hechoInicial);
                });
    }

    @Override
    public Mono<Categoria> normalizarCategoria(String nombreCategoria) {
        // Temporalmente desactivado Elasticsearch hasta que esté disponible
        // return this.categorySearchService.searchCategory(nombreCategoria)
        //         .map(CategoriaMapper::toDomain)
        //         .flatMap(c -> this.categorySearchService.findByDescripcionInDB(c.getDescripcion())
        //                 .switchIfEmpty(this.categorySearchService.findByDescripcionInDB("Sin categoría"))
        //         )
        //         .switchIfEmpty(this.categorySearchService.findByDescripcionInDB("Sin categoría"));
        
        // Búsqueda directa en la base de datos
        return this.categorySearchService.findByDescripcionInDB(nombreCategoria)
                .switchIfEmpty(this.categorySearchService.findByDescripcionInDB("Sin categoría"));
    }

}
