package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.Mapper;
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.Error404;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.ErrorDeAcceso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.dtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.impl.DinamicaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metaMapa.service.IDinamicaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;


@Service
public class DinamicaService implements IDinamicaService {


    private final WebClient webClient;
    private DinamicaRepository dinamicaRepository;

    public DinamicaService(
            DinamicaRepository dinamicaRepository,
            @Value("${APIAgregacion.api.base-url}") String baseUrl ) {
        this.dinamicaRepository = dinamicaRepository;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }


    @Override
    public Flux<HechoDTO> obtenerHechos(LocalDateTime fechaActualizacion) {
        Flux<Hecho> hechos = this.dinamicaRepository.BuscarHechos(fechaActualizacion);
        return hechos.map(Mapper::hechoToHechoDTO);
    }

    @Override
    public Mono<HechoDTO> cargarHecho(HechoInputDTO hechoInputDTO, List<FilePart> imagenes){
        this.comprobarDatos(hechoInputDTO);
        Mono<List<String>> urlsMono;
        if (imagenes == null || imagenes.isEmpty()) {
            urlsMono = Mono.just(Collections.emptyList());
        } else {
            urlsMono = this.mapearImagenAUrl(imagenes);
        }

        System.out.println("Hecho recibida: " + hechoInputDTO);
        System.out.println("Urls: " + imagenes);

        return urlsMono.flatMap(urls -> {
            HechoDTO hechoDTO = Mapper.inputToHechoDTO(hechoInputDTO);
            hechoDTO.setMultimedia(urls);
            this.notificarAgregacion(hechoDTO);

            Hecho hecho = Mapper.hechoDTOToHecho(hechoDTO);
            return this.dinamicaRepository.guardar(hecho).thenReturn(hechoDTO);
        });
    }


    @Override
    public Mono<HechoDTO> obtenerHechosPorId(Long idHechos){

        return this.dinamicaRepository.buscarHechoPorId(idHechos)
                .map(Mapper::hechoToHechoDTO)
                .switchIfEmpty(Mono.error(new Error404("No existe el hecho a buscar con el id " + idHechos)));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        return this.validadModificacion(solicitudDeModificacionDTO)
                .then(Mono.defer(() -> {
                    SolicitudDeModificacion solicitud = Mapper.solicitudDeModificacionDTOToSolicitudDeModificacion(solicitudDeModificacionDTO);
                    solicitud.setEstado(EstadoModificacion.PENDIENTE);
                    solicitud.setIdModificacion(IdHechosGenerador.generarSolicitud());
                    return this.dinamicaRepository.generarSolicitud(solicitud).thenReturn(solicitudDeModificacionDTO);
                }));
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(Long idAdministrador) {
        if (this.esAdministrador(idAdministrador)) {
            Flux<SolicitudDeModificacion> solicitud = this.dinamicaRepository.obtenerSolicitudes();
            return solicitud.map(solitud -> Mapper.solicitudDeModificacionToSolicitudDeModificacionDTO(solitud));
        } else {
            throw new ErrorDeAcceso("Solo los adminitradores pueden acceder aqui");
        }
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorId(Long idAdministrador, Long idSolicitud){
        if (this.esAdministrador(idAdministrador)) {
            Mono<SolicitudDeModificacion> solicitud =  this.dinamicaRepository.buscarSolisitudPorId(idSolicitud);
            return solicitud
                    .map(solitud -> Mapper.solicitudDeModificacionToSolicitudDeModificacionDTO(solitud))
                    .switchIfEmpty(Mono.error(new Error404("No existe el solicitud con id " + idSolicitud)));
        } else {
            throw new ErrorDeAcceso("Solo los adminitradores pueden acceder aqui");
        }
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idAdministrador, Long idSolicitud) {
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.dinamicaRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new Error404("Solicitud no encontrada"));
        }

        return this.dinamicaRepository.buscarSolisitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.dinamicaRepository.buscarHechoPorId(solicitud.getIdHecho())
                                .flatMap(hechoOriginal -> { // Hecho DTO
                                    Hecho hechoModificado = Mapper.sobreescribirHecho(hechoOriginal, solicitud.getSolicitudDehecho());
                                    this.dinamicaRepository.actualizarHecho(hechoModificado);

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                    }
                                    // Marcar la solicitud como aceptada
                                    solicitud.setEstado(EstadoModificacion.ACEPTADO);

                                    SolicitudDeModificacionDTO solicitudDTO = Mapper.solicitudDeModificacionToSolicitudDeModificacionDTO(solicitud);
                                    return Mono.just(solicitudDTO);
                                })
                );
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idAdministrador, Long idSolicitud){
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.dinamicaRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new Error404("Solicitud no encontrada"));
        }

        return this.dinamicaRepository.buscarSolisitudPorId(idSolicitud)
                .flatMap(solicitud -> {
                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                    }
                    solicitud.setEstado(EstadoModificacion.RECHAZADO);

                    SolicitudDeModificacionDTO solicitudDTO = Mapper.solicitudDeModificacionToSolicitudDeModificacionDTO(solicitud);
                    return Mono.just(solicitudDTO);
                });
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idAdministrador, Long idSolicitud, SolicitudDeModificacionDTO solicitudSugerida){
        if (!this.esAdministrador(idAdministrador)) { // Caso no es administrador
            return Mono.error(new ErrorDeAcceso("Solo los administradores pueden acceder aquí"));
        }

        if (!this.dinamicaRepository.esValidaLaSolicitud(idSolicitud)) { // Caso la solicitud no existe en el sistema
            return Mono.error(new Error404("Solicitud no encontrada"));
        }

        return this.dinamicaRepository.buscarSolisitudPorId(idSolicitud)
                .flatMap(solicitud -> // Solicitud DTO
                        this.dinamicaRepository.buscarHechoPorId(solicitud.getIdHecho())
                                .flatMap(hechoOriginal -> { // Hecho DTO
                                    Hecho hechoModificado = Mapper.sobreescribirHecho(hechoOriginal, solicitud.getSolicitudDehecho());
                                    this.dinamicaRepository.actualizarHecho(hechoModificado);

                                    if (!solicitud.getEstado().equals(EstadoModificacion.PENDIENTE)) {
                                        return Mono.error(new ErrorDeAcceso("La solicitud ya fue revisada"));
                                    }
                                    // Marcar la solicitud como aceptada
                                    solicitud.setEstado(EstadoModificacion.ACEPTADO_CON_SUGERENCIA);

                                    SolicitudDeModificacion soli = Mapper.solicitudDeModificacionDTOToSolicitudDeModificacion(solicitudSugerida);
                                    solicitud.setSolicitudDehecho(soli.getSolicitudDehecho());

                                    SolicitudDeModificacionDTO solicitudDTO = Mapper.solicitudDeModificacionToSolicitudDeModificacionDTO(solicitud);
                                    return Mono.just(solicitudDTO);
                                })
                );
    }

    private Mono<List<String>> mapearImagenAUrl(List<FilePart> imagenes){
        Path pathProyecto = Paths.get("").toAbsolutePath();
        Path directorioImagenes = pathProyecto.resolve("dinamica/src/main/resources/imagenes");

        return Flux.fromIterable(imagenes)
                .flatMap(imagen -> {
                    Long idImagen = IdHechosGenerador.generarImagen(); // Generador de id
                    // En un futuro este generador de id va a estar administrador por la BD de la imagnes
                    String originalFileName = imagen.filename();// hola.jpg
                    String extension = ""; //nuevo nombre
                    int lastDot = originalFileName.lastIndexOf('.'); // Guardo el tipo de archivo despues del punto
                    if (lastDot != -1) {
                        extension = originalFileName.substring(lastDot); // Incluye el punto (por ej: ".jpg")
                    }
                    String nuevoNombre = idImagen + extension;
                    Path destino = directorioImagenes.resolve(nuevoNombre);
                    return imagen.transferTo(destino)
                            .thenReturn("/2025-tpa-mi-no-grupo-20/dinamica/src/main/resources/imagenes/" + nuevoNombre);
                })
                .collectList(); // devuelve Mono<List<String>>
    }

    private HechoDTO hechoMapper(HechoInputDTO input, List<String> urls) {
        LocalDateTime fechaActualizacion = LocalDateTime.parse(input.getFechaAcontecimiento());
        Categoria categoria = new Categoria(input.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(input.getUbicacion().getLatitud(),input.getUbicacion().getLongitud());
        return HechoDTO.builder()
                .idFuente(1L)
                .idHecho(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(null)
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA)
                .fechaAcontecimiento(fechaActualizacion)
                .updateAt(LocalDateTime.now())
                .multimedia(urls)
                .eliminado(false)
                .idContribuyente(input.getIdContribuyente())
                .build();
    }


    private void comprobarDatos(HechoInputDTO hecho){
        if (hecho.getTitulo() == null )
            throw new IllegalArgumentException("El Titulo no puede ser nulo");
        if(hecho.getDescripcion() == null)
            throw new IllegalArgumentException("La Descripcion no puede ser nula");
        if(hecho.getCategoria() == null)
            throw new IllegalArgumentException("La Categoria no puede ser nula");
        if(hecho.getUbicacion() == null)
            throw new IllegalArgumentException("La Ubicacion no puede ser nula");
        if(hecho.getUbicacion().getLongitud() == null)
            throw new IllegalArgumentException("La Longitud de la Ubicacion no puede ser nula");
        if(hecho.getUbicacion().getLatitud() == null)
            throw new IllegalArgumentException("La Latitud de la Ubicacion no puede ser nula");
    }


    private Mono<Void> validadModificacion(SolicitudDeModificacionDTO solicitud){
        Long idContribuyente = solicitud.getSolicitudDehecho().getIdContribuyente();
        Long idHecho = solicitud.getIdHecho();
        if(idContribuyente == null) {
            return Mono.error(new ErrorDeAcceso("Un usuario anónimo no puede modificar los hechos"));
        }

        if(this.dinamicaRepository.existeUnHechoConId(idHecho)) {
            return Mono.error(new Error404("El hecho no existe"));
        }

        return this.dinamicaRepository.buscarHechoPorId(idHecho)
                .switchIfEmpty(Mono.error(new Error404("No se ha encontrado un hecho con id " + idHecho)))
                .flatMap(h -> {
                    if(h.getFechaAlta().isBefore(LocalDateTime.now().minusWeeks(1))) {
                        return Mono.error(new ErrorDeAcceso("Un contribuyente no puede solicitar modificar un hecho pasado una semana de su subida"));
                    }
                    if(!h.getIdContribuyente().equals(idContribuyente)) {
                        return Mono.error(new ErrorDeAcceso("un contribuyente solo puede modificar sus hechos"));
                    }
                    return Mono.empty();
                });
    }

    private boolean esAdministrador(Long idAdministrador){
        return this.dinamicaRepository.esAdministrador(idAdministrador);
    }

    private void notificarAgregacion(HechoDTO hecho) {
        this.webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/api/agregacion/hechos").build())
                .bodyValue(hecho)
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();
    }
}