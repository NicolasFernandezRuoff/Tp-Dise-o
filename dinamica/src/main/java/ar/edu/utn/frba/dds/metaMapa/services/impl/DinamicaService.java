package ar.edu.utn.frba.dds.metaMapa.services.impl;



import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IContribuyentesRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudesRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metaMapa.models.utils.MapperDinamica;
import ar.edu.utn.frba.dds.metaMapa.services.IDinamicaService;
import ar.edu.utn.frba.dds.metaMapa.services.port.AgregacionPort;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service
public class DinamicaService implements IDinamicaService {


    private IHechosRepository hechosRepository;
    private IContribuyentesRepository contribuyentesRespository;
    private ISolicitudesRepository solicitudesRepository;
    private AgregacionPort webClientAgregacionAdapter;


    public DinamicaService(
            IHechosRepository hechosRepository, AgregacionPort webClientAgregacionAdapter, IContribuyentesRepository contribuyentesRespository, ISolicitudesRepository solicitudesRepository) {
        this.hechosRepository = hechosRepository;
        this.contribuyentesRespository = contribuyentesRespository;
        this.webClientAgregacionAdapter = webClientAgregacionAdapter;
        this.solicitudesRepository = solicitudesRepository;
    }


    @Override
    public Flux<HechoDTO> obtenerHechos(LocalDateTime fechaActualizacion) {
        Flux<Hecho> hechos = this.hechosRepository.BuscarHechos(fechaActualizacion);
        return hechos.map(MapperDinamica::hechoToHechoDTO);
    }

    @Override
    public Mono<HechoDTO> cargarHecho(HechoInputDTO hechoInputDTO, List<FilePart> imagenes){

        Mono<List<String>> urlsMono;
        if (imagenes == null || imagenes.isEmpty()) {
            urlsMono = Mono.just(Collections.emptyList());
        } else {
            urlsMono = this.mapearImagenAUrl(imagenes);
        }
        System.out.println(hechoInputDTO);
        
        // Manejar el caso cuando idContribuyente es null (hecho anónimo)
        final Long idContribuyente = hechoInputDTO.getIdContribuyente();
        Mono<Contribuyente> contribuyenteMono;
        if (idContribuyente != null) {
            contribuyenteMono = Mono.just(
                contribuyentesRespository.findById(idContribuyente)
                    .orElseThrow(() -> new RuntimeException("Contribuyente no encontrado"))
            );
        } else {
            contribuyenteMono = Mono.just((Contribuyente) null);
        }


        return contribuyenteMono.flatMap(contribuyente -> 
            urlsMono.flatMap(urls -> {
                HechoDTO hechoDTO = MapperDinamica.inputToHechoDTO(hechoInputDTO, contribuyente);
                hechoDTO.setMultimedia(urls);
                webClientAgregacionAdapter.enviarHecho(hechoDTO);

                Hecho hecho = MapperDinamica.hechoDTOToHecho(hechoDTO, contribuyente);
                System.out.println("=== DINÁMICA SERVICE: Guardando hecho ===");
                System.out.println("Categoría que se guardará: " + hecho.getCategoria().getDescripcion());
                System.out.println("ID de categoría (si existe): " + hecho.getCategoria().getIdCategoria());
                return this.hechosRepository.guardar(hecho).thenReturn(hechoDTO);
            })
        );
    }


    @Override
    public Mono<HechoDTO> obtenerHechosPorId(Long idHechos){

        return this.hechosRepository.buscarHechoPorId(idHechos)
                .map(MapperDinamica::hechoToHechoDTO)
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No existe el hecho a buscar con el id " + idHechos)));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        return hechosRepository.buscarHechoPorId(solicitudDeModificacionDTO.getIdHecho())
                .flatMap(hecho -> {
                    Contribuyente contribuyente = contribuyentesRespository.findById(
                                                    solicitudDeModificacionDTO.getSolicitudDehecho().getIdContribuyente()
                                                    ).orElseThrow(() -> new RuntimeException("contribuyente no enconrsado"));
                    if (!contribuyente.getIdContribuyente().equals(hecho.getContribuyente().getIdContribuyente())) {
                        return Mono.error(new ErrorDeAcceso("no se puede solicitar una modificacion del hecho con id: "
                                + hecho.getId() + "dado que el contribuyente con id: "
                                + solicitudDeModificacionDTO.getSolicitudDehecho().getIdContribuyente() + "no es el creador del mismo"));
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
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorId(Long idAdministrador, Long idSolicitud){
        if (this.esAdministrador(idAdministrador)) {
            Mono<SolicitudDeModificacion> solicitud =  this.solicitudesRepository.buscarSolicitudPorId(idSolicitud);
            return solicitud
                    .map(solitud -> {
                        SolicitudDeModificacionDTO dto = MapperDinamica.solicitudDeModificacionToSolicitudDeModificacionDTO(solitud);
                        dto.setIdModificacion(idSolicitud);
                        return dto;
                    })
                    .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No existe el solicitud con id " + idSolicitud)));
        } else {
            throw new ErrorDeAcceso("Solo los adminitradores pueden acceder aqui");
        }
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idAdministrador, Long idSolicitud) {
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.solicitudesRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new RecursoNoEnocontrado("Solicitud no encontrada"));
        }

        return this.solicitudesRepository.buscarSolicitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.hechosRepository.buscarHechoPorId(solicitud.getIdHecho().getId())
                                .flatMap(hechoOriginal -> { // Hecho DTO
                                    Hecho hechoModificado = MapperDinamica.sobreescribirHecho(hechoOriginal, solicitud.getHechoAModificar(), hechoOriginal.getContribuyente());
                                    this.hechosRepository.actualizarHecho(hechoModificado);

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                    }
                                    // Marcar la solicitud como aceptada
                                    solicitud.setEstado(EstadoModificacion.ACEPTADO);

                                    Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                                    return soliModificacionDTO.map(s -> {
                                        s.setIdModificacion(solicitud.getIdSolicitud());
                                        return s;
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
            return Mono.error(new RecursoNoEnocontrado("Solicitud no encontrada"));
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
            return Mono.error(new RecursoNoEnocontrado("Solicitud no encontrada"));
        }

        Contribuyente contribuyente = contribuyentesRespository.findById(solicitudSugerida.getSolicitudDehecho().getIdContribuyente())
                .orElseThrow(() -> new RuntimeException("Contribuyente no encontrado"));


        return this.solicitudesRepository.buscarSolicitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.hechosRepository.buscarHechoPorId(solicitud.getIdHecho().getId())
                                .flatMap(hechoOriginal -> { // Hecho DTO

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                    }

                                    Hecho hechoModificado = MapperDinamica.sobreescribirHecho(hechoOriginal, solicitud.getHechoAModificar(), hechoOriginal.getContribuyente());
                                    this.hechosRepository.actualizarHecho(hechoModificado);

                                    // Marcar la solicitud como aceptada
                                    solicitud.setEstado(EstadoModificacion.ACEPTADO_CON_SUGERENCIA);

                                    Mono<SolicitudDeModificacionDTO> soliModificacionDTO = this.solicitudesRepository.generarSolicitud(solicitud).map(MapperDinamica::solicitudDeModificacionToSolicitudDeModificacionDTO);

                                    return soliModificacionDTO.map(s -> {
                                        s.setIdModificacion(solicitud.getIdSolicitud());
                                        return s;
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
            return Mono.error(new RecursoNoEnocontrado("El hecho no existe"));
        }

        return this.hechosRepository.buscarHechoPorId(idHecho)
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No se ha encontrado un hecho con id " + idHecho)))
                .flatMap(h -> {
                    if(h.getFechaAlta().isBefore(LocalDateTime.now().minusWeeks(1))) {
                        return Mono.error(new ErrorDeAcceso("Un contribuyente no puede solicitar modificar un hecho pasado una semana de su subida"));
                    }
                    if(!h.getContribuyente().getIdContribuyente().equals(idContribuyente)) {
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
                .switchIfEmpty(Mono.error(new RecursoNoEnocontrado("No se encontró un Hecho con esa id")));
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
        System.out.println("=== DINÁMICAS: Buscando contribuyente por email ===");
        System.out.println("Email recibido: '" + email + "'");
        System.out.println("Longitud del email: " + email.length());
        
        // Normalizar el email antes de buscar
        String emailNormalizado = email.toLowerCase().trim();
        System.out.println("Email normalizado: '" + emailNormalizado + "'");
        
        Optional<Contribuyente> resultado = contribuyentesRespository.findByemail(emailNormalizado);
        
        if (resultado.isEmpty()) {
            System.err.println("❌ NO SE ENCONTRÓ el contribuyente con email: " + emailNormalizado);
            System.err.println("Verificando todos los contribuyentes en la BD...");
            List<Contribuyente> todos = contribuyentesRespository.findAll();
            System.err.println("Total de contribuyentes en BD: " + todos.size());
            for (Contribuyente c : todos) {
                System.err.println("  - ID: " + c.getIdContribuyente() + ", Email: '" + c.getEmail() + "' (length: " + c.getEmail().length() + ")");
                if (c.getEmail().equalsIgnoreCase(emailNormalizado)) {
                    System.err.println("    ⚠️  MATCH ENCONTRADO CON CASE INSENSITIVE!");
                }
            }
            throw new RuntimeException("Contribuyente no encontrado con email: " + emailNormalizado);
        }
        
        Contribuyente contribuyente = resultado.get();
        System.out.println("✅ Contribuyente ENCONTRADO:");
        System.out.println("  - ID: " + contribuyente.getIdContribuyente());
        System.out.println("  - Email: " + contribuyente.getEmail());
        System.out.println("  - Nombre: " + contribuyente.getNombre() + " " + contribuyente.getApellido());
        
        return contribuyente;
    }

}