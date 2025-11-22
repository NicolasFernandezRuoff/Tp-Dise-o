package ar.edu.utn.frba.dds.metaMapa.services.impl;



import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.HechoPropuesto;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.SolicitudDeModificacionException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IContribuyentesRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudesRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.JpaCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metaMapa.models.utils.MapperDinamica;
import ar.edu.utn.frba.dds.metaMapa.services.IDinamicaService;
import ar.edu.utn.frba.dds.metaMapa.services.port.AgregacionPort;
import io.sentry.Sentry;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service
public class DinamicaService implements IDinamicaService {


    private IHechosRepository hechosRepository;
    private IContribuyentesRepository contribuyentesRespository;
    private ISolicitudesRepository solicitudesRepository;
    private AgregacionPort webClientAgregacionAdapter;
    private JpaCategoriaRepository categoriaRepository;
    private ar.edu.utn.frba.dds.metaMapa.services.port.impl.WebClientAuthSSOAdapter webClientAuthSSOAdapter;


    public DinamicaService(
            IHechosRepository hechosRepository, AgregacionPort webClientAgregacionAdapter, IContribuyentesRepository contribuyentesRespository, ISolicitudesRepository solicitudesRepository, JpaCategoriaRepository categoriaRepository, ar.edu.utn.frba.dds.metaMapa.services.port.impl.WebClientAuthSSOAdapter webClientAuthSSOAdapter) {
        this.hechosRepository = hechosRepository;
        this.contribuyentesRespository = contribuyentesRespository;
        this.webClientAgregacionAdapter = webClientAgregacionAdapter;
        this.solicitudesRepository = solicitudesRepository;
        this.categoriaRepository = categoriaRepository;
        this.webClientAuthSSOAdapter = webClientAuthSSOAdapter;
    }


    @Override
    public Flux<HechoDTO> obtenerHechos(LocalDateTime fechaActualizacion) {
        Flux<Hecho> hechos = this.hechosRepository.BuscarHechos(fechaActualizacion);
        return hechos.map(MapperDinamica::hechoToHechoDTO);
    }

    @Override
    public Flux<HechoDTO> obtenerHechosPorContribuyente(Long idContribuyente, LocalDateTime fechaActualizacion) {
        Flux<Hecho> hechos = this.hechosRepository.BuscarHechosPorContribuyente(idContribuyente, fechaActualizacion);
        return hechos.map(MapperDinamica::hechoToHechoDTO);
    }

    @Override
    public Mono<HechoDTO> cargarHecho(HechoInputDTO hechoInputDTO, List<FilePart> imagenes){
        System.out.println("=== [DINÁMICA SERVICE] Cargar Hecho ===");
        System.out.println("HechoInputDTO: " + hechoInputDTO);

        Mono<List<String>> urlsMono;
        if (imagenes == null || imagenes.isEmpty()) {
            System.out.println("No hay imágenes para procesar");
            urlsMono = Mono.just(Collections.emptyList());
        } else {
            System.out.println("Procesando " + imagenes.size() + " imagen(es)");
            urlsMono = this.mapearImagenAUrl(imagenes);
        }

        // El idContribuyente viene del controller (ID del usuario de auth-sso o null si es anónimo)
        final Long idContribuyente = hechoInputDTO.getIdContribuyente();
        System.out.println("ID Contribuyente (de auth-sso): " + idContribuyente);

        return urlsMono.flatMap(urls -> {
            System.out.println("URLs de imágenes obtenidas: " + urls.size());
            HechoDTO hechoDTO = MapperDinamica.inputToHechoDTO(hechoInputDTO, idContribuyente);
            // Pasar el email del contribuyente si está disponible
            if (hechoInputDTO.getEmailContribuyente() != null) {
                hechoDTO.setEmailContribuyente(hechoInputDTO.getEmailContribuyente());
            }
            hechoDTO.setMultimedia(urls);
            System.out.println("HechoDTO creado: " + hechoDTO);
            System.out.println("  - ID Hecho Externo: " + hechoDTO.getIdHechoExterno());
            System.out.println("  - ID Fuente: " + hechoDTO.getIdFuente());
            System.out.println("  - ID Contribuyente (auth-sso): " + hechoDTO.getIdContribuyente());

            System.out.println("Enviando hecho al Agregador...");
            webClientAgregacionAdapter.enviarHecho(hechoDTO);
            System.out.println(" Hecho enviado al Agregador");

            // Buscar la categoría existente (las categorías están precargadas en la BD)
            String descripcionCategoria = hechoDTO.getCategoria();
            System.out.println("Buscando categoría: " + descripcionCategoria);

            return Mono.fromCallable(() -> {
                // Primero intentar búsqueda exacta
                Optional<Categoria> categoriaExistente = categoriaRepository.findByDescripcion(descripcionCategoria);
                if (categoriaExistente.isEmpty()) {
                    // Si no se encuentra, intentar búsqueda case-insensitive y sin espacios
                    categoriaExistente = categoriaRepository.findByDescripcionIgnoreCaseAndTrim(descripcionCategoria);
                }

                if (categoriaExistente.isPresent()) {
                    System.out.println(" Categoría encontrada con ID: " + categoriaExistente.get().getIdCategoria());
                    return categoriaExistente.get();
                } else {
                    System.err.println(" ERROR: Categoría no encontrada: '" + descripcionCategoria + "'");
                    throw new RuntimeException("La categoría '" + descripcionCategoria + "' no existe en la base de datos. Las categorías deben estar precargadas.");
                }
            })
            .subscribeOn(Schedulers.boundedElastic())
            .flatMap(categoria -> {
                Hecho hecho = MapperDinamica.hechoDTOToHecho(hechoDTO, idContribuyente, categoria);
                System.out.println("=== [DINÁMICA SERVICE] Guardando hecho en BD ===");
                System.out.println("  - Título: " + hecho.getTitulo());
                System.out.println("  - Categoría: " + hecho.getCategoria().getDescripcion());
                System.out.println("  - ID de categoría: " + hecho.getCategoria().getIdCategoria());
                System.out.println("  - ID Contribuyente (auth-sso): " + (hecho.getIdContribuyente() != null ? hecho.getIdContribuyente() : "ANÓNIMO"));

                return this.hechosRepository.guardar(hecho)
                        .doOnSuccess(h -> {
                            System.out.println(" [DINÁMICA SERVICE] Hecho guardado exitosamente en BD:");
                            System.out.println("  - ID: " + h.getId());
                            System.out.println("  - Título: " + h.getTitulo());
                            System.out.println("  - ID Contribuyente (auth-sso): " + (h.getIdContribuyente() != null ? h.getIdContribuyente() : "ANÓNIMO"));
                        })
                        .doOnError(err -> {
                            System.err.println(" [DINÁMICA SERVICE] Error al guardar hecho en BD:");
                            System.err.println("  - Mensaje: " + err.getMessage());
                            err.printStackTrace();
                        })
                        .thenReturn(hechoDTO);
            });
        });
    }


    @Override
    public Mono<HechoDTO> obtenerHechosPorId(Long idHechos){

        return this.hechosRepository.buscarHechoPorId(idHechos)
                .map(MapperDinamica::hechoToHechoDTO)
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("hecho", idHechos)));
    }

    @Override
    public Mono<HechoDTO> actualizarHecho(Long idHecho, HechoInputDTO hechoInputDTO, List<FilePart> imagenes) {
        System.out.println("=== [DINÁMICA SERVICE] Actualizar Hecho ===");
        System.out.println("ID Hecho: " + idHecho);
        System.out.println("HechoInputDTO: " + hechoInputDTO);

        Mono<List<String>> urlsMono;
        if (imagenes == null || imagenes.isEmpty()) {
            System.out.println("No hay imágenes para procesar");
            urlsMono = Mono.just(Collections.emptyList());
        } else {
            System.out.println("Procesando " + imagenes.size() + " imagen(es)");
            urlsMono = this.mapearImagenAUrl(imagenes);
        }

        return this.hechosRepository.buscarHechoPorId(idHecho)
                //.switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No existe el hecho con id " + idHecho)))
                .flatMap(hechoExistente -> {
                    // Usar el idContribuyente del input o mantener el del hecho existente
                    final Long idContribuyente = hechoInputDTO.getIdContribuyente() != null ?
                            hechoInputDTO.getIdContribuyente() :
                            hechoExistente.getIdContribuyente(); // ID del usuario de auth-sso

                    return urlsMono.flatMap(urls -> {
                        HechoDTO hechoDTO = MapperDinamica.inputToHechoDTO(hechoInputDTO, idContribuyente);
                        // Pasar el email del contribuyente si está disponible
                        if (hechoInputDTO.getEmailContribuyente() != null) {
                            hechoDTO.setEmailContribuyente(hechoInputDTO.getEmailContribuyente());
                        }
                        hechoDTO.setMultimedia(urls.isEmpty() ? hechoExistente.getMultimedia() : urls);
                        hechoDTO.setIdHechoExterno(idHecho);

                        // Buscar la categoría existente (las categorías están precargadas en la BD)
                        String descripcionCategoria = hechoDTO.getCategoria();

                        return Mono.fromCallable(() -> {
                            // Primero intentar búsqueda exacta
                            Optional<Categoria> categoriaExistente = categoriaRepository.findByDescripcion(descripcionCategoria);
                            if (categoriaExistente.isEmpty()) {
                                // Si no se encuentra, intentar búsqueda case-insensitive y sin espacios
                                categoriaExistente = categoriaRepository.findByDescripcionIgnoreCaseAndTrim(descripcionCategoria);
                            }

                            if (categoriaExistente.isPresent()) {
                                return categoriaExistente.get();
                            } else {
                                throw new RuntimeException("La categoría '" + descripcionCategoria + "' no existe en la base de datos. Las categorías deben estar precargadas.");
                            }
                        })
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(categoria -> {
                            Hecho hechoActualizado = MapperDinamica.hechoDTOToHecho(hechoDTO, idContribuyente, categoria);
                            hechoActualizado.setId(idHecho);
                            hechoActualizado.setFechaAlta(hechoExistente.getFechaAlta());
                            hechoActualizado.setOrigen(hechoExistente.getOrigen());
                            hechoActualizado.setIdFuente(hechoExistente.getIdFuente());
                            hechoActualizado.setEliminado(hechoExistente.isEliminado());
                            hechoActualizado.setUpdateAt(LocalDateTime.now());

                            return this.hechosRepository.guardar(hechoActualizado)
                                    .doOnSuccess(h -> System.out.println("[DINÁMICA SERVICE] Hecho actualizado en BD con ID: " + h.getId()))
                                    .doOnError(err -> System.err.println(" [DINÁMICA SERVICE] Error al actualizar hecho: " + err.getMessage()))
                                    .thenReturn(hechoDTO);
                        });
                    });
                });
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        return hechosRepository.buscarHechoPorId(solicitudDeModificacionDTO.getIdHecho())
                .flatMap(hecho -> {
                    Contribuyente contribuyente = contribuyentesRespository.findById(
                                                    solicitudDeModificacionDTO.getSolicitudDehecho().getIdContribuyente()
                                                    ).orElseThrow(() -> new RuntimeException("contribuyente no enconrsado"));
                    if (!contribuyente.getIdContribuyente().equals(hecho.getContribuyente().getIdContribuyente())) {
                        return Mono.error(new SolicitudDeModificacionException("El hecho con id "+hecho.getId()+" no pertenece al contribuyente con id "+ solicitudDeModificacionDTO.getSolicitudDehecho().getIdContribuyente()));
                    Long idContribuyenteSolicitud = solicitudDeModificacionDTO.getSolicitudDehecho().getIdContribuyente();
                    Long idContribuyenteHecho = hecho.getIdContribuyente(); // ID del usuario de auth-sso

                    if (idContribuyenteHecho == null || !idContribuyenteHecho.equals(idContribuyenteSolicitud)) {
                        return Mono.error(new ErrorDeAcceso("no se puede solicitar una modificacion del hecho con id: "
                                + hecho.getId() + " dado que el contribuyente con id: "
                                + idContribuyenteSolicitud + " no es el creador del mismo"));
                    }
                    return this.validadModificacion(solicitudDeModificacionDTO)
                            .then(Mono.defer(() -> {
                                SolicitudDeModificacion solicitud =
                                        MapperDinamica.solicitudDeModificacionDTOToSolicitudDeModificacion(
                                                solicitudDeModificacionDTO, hecho
                                        );
                                solicitud.setEstado(EstadoModificacion.PENDIENTE);
                                Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                                return soliModificacionDTO.map(s -> {
                                    s.setIdModificacion(solicitud.getIdSolicitud());
                                    return s;
                                });
                            }));
                });
    }


    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(Long idAdministrador) {
        if (this.esAdministrador(idAdministrador)) {
            Flux<SolicitudDeModificacion> solicitud = this.solicitudesRepository.obtenerSolicitudes();
            return solicitud.map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);
        } else {
            throw new ErrorDeAcceso("Solo los adminitradores pueden acceder aqui");
        }
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPorContribuyente(Long idContribuyente) {
        Flux<SolicitudDeModificacion> solicitudes = this.solicitudesRepository.obtenerSolicitudesPorContribuyente(idContribuyente);
        return solicitudes.map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorId(Long idAdministrador, Long idSolicitud){
        if (this.esAdministrador(idAdministrador)) {
            Mono<SolicitudDeModificacion> solicitud =  this.solicitudesRepository.buscarSolicitudPorId(idSolicitud);
            return solicitud
                    .map(solitud -> {
                        SolicitudDeModificacionDTO dto = MapperDinamica.solicitudDeModificacionToSolicitudDeModificacionDTO(solitud);
                        dto.setIdModificacion(idSolicitud);
                        return dto;
                    })
                    .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("solicitud", idSolicitud)));
        } else {
            throw new ErrorDeAcceso("Solo los adminitradores pueden acceder aqui");
        }
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorIdParaContribuyente(Long idContribuyente, Long idSolicitud){
        Mono<SolicitudDeModificacion> solicitud = this.solicitudesRepository.buscarSolicitudPorId(idSolicitud);
        return solicitud
                .flatMap(sol -> {
                    // Verificar que la solicitud pertenece al contribuyente
                    if (sol.getHechoAModificar() != null &&
                        sol.getHechoAModificar().getIdContribuyente() != null &&
                        sol.getHechoAModificar().getIdContribuyente().equals(idContribuyente)) {
                        SolicitudDeModificacionDTO dto = MapperDinamica.solicitudDeModificacionToSolicitudDeModificacionDTO(sol);
                        dto.setIdModificacion(idSolicitud);
                        return Mono.just(dto);
                    } else {
                        return Mono.error(new ErrorDeAcceso("La solicitud no pertenece al contribuyente"));
                    }
                })
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No existe la solicitud con id " + idSolicitud)));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idAdministrador, Long idSolicitud) {
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.solicitudesRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new RecursoNoEnocontrado("Solicitud", idSolicitud));
        }

        return this.solicitudesRepository.buscarSolicitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.hechosRepository.buscarHechoPorId(solicitud.getIdHecho().getId())
                                .flatMap(hechoOriginal -> { // Hecho DTO
                                    Hecho hechoModificado = MapperDinamica.sobreescribirHecho(hechoOriginal, solicitud.getHechoAModificar(), hechoOriginal.getContribuyente());
                                    this.hechosRepository.actualizarHecho(hechoModificado);

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new SolicitudDeModificacionException("solicitud ya fue revisada"));
                                    }
                                    // Marcar la solicitud como aceptada
                                    solicitud.setEstado(EstadoModificacion.ACEPTADO);
                                    // Buscar la categoría existente antes de sobreescribir
                                    String descripcionCategoria = solicitud.getHechoAModificar().getCategoria();
                                    return Mono.fromCallable(() -> {
                                        // Primero intentar búsqueda exacta
                                        Optional<Categoria> categoriaExistente = categoriaRepository.findByDescripcion(descripcionCategoria);
                                        if (categoriaExistente.isEmpty()) {
                                            // Si no se encuentra, intentar búsqueda case-insensitive y sin espacios
                                            categoriaExistente = categoriaRepository.findByDescripcionIgnoreCaseAndTrim(descripcionCategoria);
                                        }

                                        if (categoriaExistente.isPresent()) {
                                            return categoriaExistente.get();
                                        } else {
                                            throw new RuntimeException("La categoría '" + descripcionCategoria + "' no existe en la base de datos. Las categorías deben estar precargadas.");
                                        }
                                    })
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .flatMap(categoria -> {
                                        if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                            return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                        }

                                        Hecho hechoModificado = MapperDinamica.sobreescribirHechoConCategoria(hechoOriginal, solicitud.getHechoAModificar(), hechoOriginal.getIdContribuyente(), categoria);
                                        this.hechosRepository.actualizarHecho(hechoModificado);

                                        // Marcar la solicitud como aceptada
                                        solicitud.setEstado(EstadoModificacion.ACEPTADO);

                                        Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                                        return soliModificacionDTO.map(s -> {
                                            s.setIdModificacion(solicitud.getIdSolicitud());
                                            return s;
                                        });
                                    });
                                })
                );
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idAdministrador, Long idSolicitud){
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.solicitudesRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new RecursoNoEnocontrado("Solicitud", idSolicitud));
        }

        return this.solicitudesRepository.buscarSolicitudPorId(idSolicitud)
                .flatMap(solicitud -> {
                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                    }
                    solicitud.setEstado(EstadoModificacion.RECHAZADO);

                    Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                    return soliModificacionDTO.map(s -> {
                        s.setIdModificacion(solicitud.getIdSolicitud());
                        return s;
                    });
                });
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idAdministrador, Long idSolicitud, SolicitudDeModificacionDTO solicitudSugerida){
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.solicitudesRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new RecursoNoEnocontrado("Solicitud", idSolicitud));
        }

        return this.solicitudesRepository.buscarSolicitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.hechosRepository.buscarHechoPorId(solicitud.getIdHecho().getId())
                                .flatMap(hechoOriginal -> { // Hecho DTO

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                    }

                                    // Buscar la categoría de la sugerencia del administrador
                                    String descripcionCategoria = solicitudSugerida.getSolicitudDehecho().getCategoria().getCategoria();
                                    return Mono.fromCallable(() -> {
                                        // Primero intentar búsqueda exacta
                                        Optional<Categoria> categoriaExistente = categoriaRepository.findByDescripcion(descripcionCategoria);
                                        if (categoriaExistente.isEmpty()) {
                                            // Si no se encuentra, intentar búsqueda case-insensitive y sin espacios
                                            categoriaExistente = categoriaRepository.findByDescripcionIgnoreCaseAndTrim(descripcionCategoria);
                                        }

                                        if (categoriaExistente.isPresent()) {
                                            return categoriaExistente.get();
                                        } else {
                                            throw new RuntimeException("La categoría '" + descripcionCategoria + "' no existe en la base de datos. Las categorías deben estar precargadas.");
                                        }
                                    })
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .flatMap(categoria -> {
                                        if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                            return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                        }

                                        // Convertir HechoInputDTO a HechoPropuesto
                                        HechoPropuesto hechoPropuestoSugerido = MapperDinamica.hechoInputDTOToHechoPropuesto(solicitudSugerida.getSolicitudDehecho());

                                        // Usar la sugerencia del administrador en lugar de la solicitud original
                                        Hecho hechoModificado = MapperDinamica.sobreescribirHechoConCategoria(hechoOriginal, hechoPropuestoSugerido, hechoOriginal.getIdContribuyente(), categoria);
                                        this.hechosRepository.actualizarHecho(hechoModificado);

                                        // Marcar la solicitud como aceptada
                                        solicitud.setEstado(EstadoModificacion.ACEPTADO_CON_SUGERENCIA);

                                        Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                                        return soliModificacionDTO.map(s -> {
                                            s.setIdModificacion(solicitud.getIdSolicitud());
                                            return s;
                                        });
                                    });
                                })
                );
    }

    private Mono<List<String>> mapearImagenAUrl(List<FilePart> imagenes) {
        Path pathProyecto = Paths.get("").toAbsolutePath();
        Path directorioImagenes = pathProyecto.resolve("gestionUsuario/src/main/resources/static/img");

        try {
            Files.createDirectories(directorioImagenes); // Asegura que exista
        } catch (IOException e) {
            Sentry.captureException(e);
            return Mono.error(new RuntimeException("No se pudo crear el directorio de imágenes", e));
        }

        return Flux.fromIterable(imagenes)
                .flatMap(imagen -> {
                    Long idImagen = IdHechosGenerador.generarImagen();
                    String originalFileName = imagen.filename();
                    String extension = "";

                    int lastDot = originalFileName.lastIndexOf('.');
                    if (lastDot != -1) {
                        extension = originalFileName.substring(lastDot);
                    }

                    String nuevoNombre = idImagen + extension;
                    Path destino = directorioImagenes.resolve(nuevoNombre);

                    return imagen.transferTo(destino)
                            // Devolvemos la URL pública
                            .thenReturn("/img/" + nuevoNombre);
                })
                .collectList();
    }

    private Mono<Void> validadModificacion(SolicitudDeModificacionDTO solicitud){
        Long idContribuyente = solicitud.getSolicitudDehecho().getIdContribuyente();
        Long idHecho = solicitud.getIdHecho();
        if(idContribuyente == null) {
            return Mono.error(new ErrorDeAcceso("Un usuario anónimo no puede modificar los hechos"));
        }

        if(!this.hechosRepository.existeUnHechoConId(idHecho)) {
            return Mono.error(new RecursoNoEnocontrado("hecho", idHecho));
        }

        // Validar si ya existe una solicitud pendiente para este hecho
        if(this.solicitudesRepository.existeSolicitudPendienteParaHecho(idHecho)) {
            return Mono.error(new ErrorDeAcceso("Ya existe una solicitud de modificación pendiente para este hecho"));
        }

        return this.hechosRepository.buscarHechoPorId(idHecho)
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("hecho", idHecho)))
                .flatMap(h -> {
                    if(h.getFechaAlta().isBefore(LocalDateTime.now().minusWeeks(1))) {
                        return Mono.error(new ErrorDeAcceso("Un contribuyente no puede solicitar modificar un hecho pasado una semana de su subida"));
                    }
                    if(h.getIdContribuyente() == null || !h.getIdContribuyente().equals(idContribuyente)) {
                        return Mono.error(new ErrorDeAcceso("un contribuyente solo puede modificar sus hechos"));
                    }
                    return Mono.empty();
                });
    }

    private boolean esAdministrador(Long idContribuyente) {
        return contribuyentesRespository.esAdministrador(idContribuyente)
                .orElse(false);
    }


    public Mono<HechoDTO> eliminarHecho(Long idHecho) {
        return this.hechosRepository.marcarComoEliminado(idHecho)
                .map(h -> MapperDinamica.hechoToHechoDTO(h))
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("hecho", idHecho)));
    }

    public Mono<Contribuyente> crearContribuyente(ContribuyenteDTO contribuyenteDTO) {
        Contribuyente contribuyente = MapperDinamica.DTOToContribuyente(contribuyenteDTO);
        return Mono.just(contribuyentesRespository.save(contribuyente));
    }

    @Override
    public Contribuyente obtenerContribuyentePorId(Long idContribuyente){
        Contribuyente contribuyente = contribuyentesRespository.findById(idContribuyente).orElseThrow(() -> new RuntimeException("Contribuyente no encontrado"));;
        return contribuyente;
    }

    @Override
    public Contribuyente obtenerContribuyentePorEmail(String email){
        // Este método ya no se usa para cargar hechos, pero se mantiene por compatibilidad
        // Para cargar hechos, usar obtenerUsuarioDesdeAuthSSO() directamente
        Optional<Contribuyente> resultado = contribuyentesRespository.findByemail(email.toLowerCase().trim());
        return resultado.orElseThrow(() -> new RuntimeException("Contribuyente no encontrado con email: " + email));
    }

    @Override
    public ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO obtenerUsuarioDesdeAuthSSO(String email) {
        System.out.println("=== DINÁMICAS: Obteniendo usuario desde auth-sso ===");
        System.out.println("Email recibido: '" + email + "'");

        // Normalizar el email antes de buscar
        String emailNormalizado = email.toLowerCase().trim();
        System.out.println("Email normalizado: '" + emailNormalizado + "'");

        try {
            ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO usuarioAuthSSO =
                webClientAuthSSOAdapter.obtenerUsuarioPorEmail(emailNormalizado).block();

            if (usuarioAuthSSO != null) {
                System.out.println(" Usuario obtenido desde auth-sso:");
                System.out.println("  - ID: " + usuarioAuthSSO.getId());
                System.out.println("  - Email: " + usuarioAuthSSO.getEmail());
                System.out.println("  - Nombre: " + usuarioAuthSSO.getNombre() + " " + usuarioAuthSSO.getApellido());
                System.out.println("  - Rol: " + usuarioAuthSSO.getRol());
                return usuarioAuthSSO;
            } else {
                System.err.println(" No se pudo obtener usuario desde auth-sso para email: " + emailNormalizado);
                throw new RuntimeException("Usuario no encontrado en auth-sso con email: " + emailNormalizado);
            }
        } catch (Exception e) {
            System.err.println(" Error al obtener usuario desde auth-sso: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener usuario desde auth-sso con email: " + emailNormalizado + ": " + e.getMessage(), e);
        }
    }

}