package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class SolicitudesService implements ISolicitudesService {
    private final WebClient webClientAgregador;
    private final WebClient webClientDinamica;
    private final ContribuyenteService contribuyenteService;

    public SolicitudesService(
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica,
            ContribuyenteService contribuyenteService
    ) {
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
        this.contribuyenteService = contribuyenteService;
    }

    @Override
    public Flux<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion(){
        System.out.println("=== [SOLICITUDES SERVICE] Obtener Solicitudes Eliminación ===");
        System.out.println("Llamando GET a /solicitudes en Agregador");
        
        return webClientAgregador.get()
                .uri("/solicitudes")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    System.err.println(" Error HTTP al obtener solicitudes: " + response.statusCode());
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /solicitudes no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener solicitudes: " + response.statusCode()));
                })
                .bodyToMono(new ParameterizedTypeReference<List<SolicitudDeEliminacionDTO>>() {})
                .flatMapMany(Flux::fromIterable)
                .doOnNext(solicitud -> {
                    System.out.println("Solicitud recibida: ID=" + solicitud.getIdSolicitud() + 
                                     ", ID Hecho=" + solicitud.getIdHecho() + 
                                     ", ID Contribuyente=" + solicitud.getIdContribuyente() +
                                     ", Contribuyente=" + (solicitud.getContribuyente() != null ? solicitud.getContribuyente().getIdContribuyente() : "null"));
                })
                .flatMap(solicitud -> {
                    // Enriquecer con contribuyente si existe
                    Long idContribuyente = solicitud.getIdContribuyente();
                    if (idContribuyente != null) {
                        System.out.println("Enriqueciendo solicitud ID=" + solicitud.getIdSolicitud() + " con contribuyente ID=" + idContribuyente);
                        return contribuyenteService.obtenerContribuyente(idContribuyente)
                                .doOnNext(contribuyente -> {
                                    System.out.println("Contribuyente obtenido para solicitud ID=" + solicitud.getIdSolicitud() + 
                                                     ": ID=" + contribuyente.getIdContribuyente() + 
                                                     ", Email=" + contribuyente.getEmail());
                                    solicitud.setContribuyente(contribuyente);
                                })
                                .thenReturn(solicitud)
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener contribuyente ID=" + idContribuyente + " para solicitud ID=" + solicitud.getIdSolicitud() + ": " + error.getMessage());
                                    return Mono.just(solicitud);
                                });
                    } else {
                        System.out.println("Solicitud ID=" + solicitud.getIdSolicitud() + " sin contribuyente (anónima)");
                        return Mono.just(solicitud);
                    }
                })
                .doOnComplete(() -> System.out.println("Fin de solicitudes de eliminación"))
                .doOnError(e -> {
                    System.err.println(" Error al obtener solicitudes de eliminación: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(Long idContribuyente) {
        return webClientDinamica.get()
                .uri("/1/solicitudes/contribuyente/{idContribuyente}", idContribuyente)
                .retrieve()
                .bodyToFlux(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();

                    return contribuyenteService.obtenerContribuyente(idContrib)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al obtener solicitudes: " + e.getMessage()));
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerTodasLasSolicitudes(Long idAdministrador) {
        return webClientDinamica.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/1/solicitudes")
                        .queryParam("idAdministrador", idAdministrador)
                        .build())
                .retrieve()
                .bodyToFlux(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();

                    return contribuyenteService.obtenerContribuyente(idContrib)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al obtener todas las solicitudes: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> buscarSolicitudPorId(Long id, Long idContribuyente) {
        return webClientDinamica.get()
                .uri("/1/solicitudes/{id}/contribuyente/{idContribuyente}", id, idContribuyente)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
                    return contribuyenteService.obtenerContribuyente(idContrib)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al buscar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> buscarSolicitudPorIdComoAdmin(Long id, Long idAdministrador) {
        return webClientDinamica.get()
                .uri("/1/solicitudes/{id}?idAdministrador={idAdministrador}", id, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
                    return contribuyenteService.obtenerContribuyente(idContrib)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al buscar solicitud como admin: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/aceptacion?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al aprobar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/rechazo?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al rechazar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aceptarConSugerencia(Long idFuente, Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/sugerencia?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .bodyValue(solicitudSugerida)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al aceptar con sugerencia: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> buscarSolicitudPorIdEliminacion(Long idSolicitud){
        System.out.println("=== [SOLICITUDES SERVICE] Buscar Solicitud Eliminación por ID ===");
        System.out.println("ID Solicitud: " + idSolicitud);
        
        return webClientAgregador.get()
                .uri("/solicitudes/{id}", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .doOnNext(solicitud -> {
                    System.out.println("Solicitud obtenida: ID=" + solicitud.getIdSolicitud() + 
                                     ", ID Hecho=" + solicitud.getIdHecho() + 
                                     ", ID Contribuyente=" + solicitud.getIdContribuyente());
                })
                .flatMap(solicitud -> {
                    Long idContribuyente = solicitud.getIdContribuyente();
                    if (idContribuyente != null) {
                        System.out.println("Enriqueciendo solicitud con contribuyente ID: " + idContribuyente);
                        return contribuyenteService.obtenerContribuyente(idContribuyente)
                                .doOnNext(contribuyente -> {
                                    System.out.println("Contribuyente obtenido: ID=" + contribuyente.getIdContribuyente() + 
                                                     ", Email=" + contribuyente.getEmail());
                                    solicitud.setContribuyente(contribuyente);
                                })
                                .thenReturn(solicitud)
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener contribuyente: " + error.getMessage());
                                    return Mono.just(solicitud);
                                });
                    } else {
                        System.out.println("Solicitud sin contribuyente (anónima)");
                        return Mono.just(solicitud);
                    }
                })
                .doOnSuccess(s -> System.out.println("Solicitud de eliminación obtenida exitosamente"))
                .doOnError(e -> {
                    System.err.println("❌ Error al buscar solicitud de eliminación: " + e.getMessage());
                    e.printStackTrace();
                })
                .onErrorResume(error -> {
                    System.err.println("Error al buscar solicitud de eliminación por ID " + idSolicitud + ": " + error.getMessage());
                    return Mono.empty();
                });
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aprobarSolicitudEliminacion(Long idSolicitud) {
        System.out.println("=== [SOLICITUDES SERVICE] Aprobar Solicitud Eliminación ===");
        System.out.println("ID Solicitud: " + idSolicitud);
        System.out.println("Llamando PATCH a /solicitudes/" + idSolicitud + "/aceptacion en Agregador");
        
        return webClientAgregador.patch()
                .uri("/solicitudes/{idSolicitud}/aceptacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .doOnNext(solicitudEliminacion -> {
                    System.out.println("✅ Solicitud aprobada exitosamente: ID=" + solicitudEliminacion.getIdSolicitud());
                })
                .then(Mono.empty())
                .cast(SolicitudDeModificacionDTO.class)
                .doOnError(e -> {
                    System.err.println("❌ Error al aprobar solicitud de eliminación: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudEliminacion(Long idSolicitud) {
        System.out.println("=== [SOLICITUDES SERVICE] Rechazar Solicitud Eliminación ===");
        System.out.println("ID Solicitud: " + idSolicitud);
        System.out.println("Llamando PATCH a /solicitudes/" + idSolicitud + "/cancelacion en Agregador");
        
        return webClientAgregador.patch()
                .uri("/solicitudes/{idSolicitud}/cancelacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .doOnNext(solicitudEliminacion -> {
                    System.out.println("✅ Solicitud rechazada exitosamente: ID=" + solicitudEliminacion.getIdSolicitud());
                })
                .then(Mono.empty())
                .cast(SolicitudDeModificacionDTO.class)
                .doOnError(e -> {
                    System.err.println("❌ Error al rechazar solicitud de eliminación: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO) {
        System.out.println("=== [SOLICITUDES SERVICE] Crear Solicitud Eliminación ===");
        System.out.println("ID Hecho: " + solicitudDeEliminacionDTO.getIdHecho());
        System.out.println("ID Contribuyente: " + solicitudDeEliminacionDTO.getIdContribuyente());
        System.out.println("Motivo: " + solicitudDeEliminacionDTO.getMotivoDeEliminacion());
        
        return webClientAgregador.post()
                .uri("/solicitudes")
                .bodyValue(solicitudDeEliminacionDTO)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .doOnNext(s -> {
                    System.out.println(" Solicitud de eliminación creada exitosamente:");
                    System.out.println("  - ID Solicitud: " + s.getIdSolicitud());
                    System.out.println("  - ID Hecho: " + s.getIdHecho());
                    System.out.println("  - ID Contribuyente: " + s.getIdContribuyente());
                })
                .onErrorResume(WebClientResponseException.class, e -> {
                    System.err.println(" Error al crear solicitud: " + e.getStatusCode() + " " + e.getMessage());
                    System.err.println("Respuesta del servidor: " + e.getResponseBodyAsString());
                    
                    String responseBody = e.getResponseBodyAsString();
                    
                    // Verificar si la respuesta indica rechazo por spam
                    if (responseBody != null && (responseBody.contains("RECHAZADO_SPAM") || responseBody.contains("RECHAZADA_SPAM") || responseBody.contains("spam"))) {
                        System.out.println(" Solicitud rechazada por detección de spam");
                        return Mono.error(new RuntimeException("La solicitud fue rechazada automáticamente por detección de spam. Por favor, verifica el contenido del motivo de eliminación."));
                    }
                    
                    // Propagar el error con el mensaje completo del ExceptionDTO
                    if (e.getStatusCode().value() == 400) {
                        // Error de validación (ej: HechoAlreadyRequested)
                        // Extraer el mensaje del ExceptionDTO si está presente
                        String mensajeError = extraerMensajeError(responseBody);
                        if (mensajeError != null && !mensajeError.isEmpty()) {
                            return Mono.error(new RuntimeException(mensajeError));
                        }
                        return Mono.error(new RuntimeException("Error al crear solicitud: " + responseBody));
                    } else {
                        return Mono.error(new RuntimeException("Error al crear solicitud: " + e.getMessage()));
                    }
                })
                .doOnError(error -> {
                    System.err.println("Error completo al crear solicitud: " + error.getMessage());
                    error.printStackTrace();
                });
    }

    //
    // Extrae el mensaje de error del ExceptionDTO del cuerpo de la respuesta
    // @param responseBody Cuerpo de la respuesta JSON
    // @return Mensaje de error extraído o null si no se puede parsear
    //
    private String extraerMensajeError(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return null;
        }
        
        try {
            // Intentar extraer el mensaje del JSON del ExceptionDTO
            // Formato esperado: {"errorName":"HechoAlreadyRequested","msg":"¡Hecho con ID: 1 ya ha sido solicitado para eliminar!"}
            if (responseBody.contains("\"msg\"")) {
                int inicioMsg = responseBody.indexOf("\"msg\"");
                int inicioValor = responseBody.indexOf("\"", inicioMsg + 5) + 1;
                int finValor = responseBody.indexOf("\"", inicioValor);
                if (finValor > inicioValor) {
                    return responseBody.substring(inicioValor, finValor);
                }
            }
            // Si contiene "errorName", intentar extraer ese también
            if (responseBody.contains("\"errorName\"")) {
                int inicioErrorName = responseBody.indexOf("\"errorName\"");
                int inicioValor = responseBody.indexOf("\"", inicioErrorName + 10) + 1;
                int finValor = responseBody.indexOf("\"", inicioValor);
                if (finValor > inicioValor) {
                    String errorName = responseBody.substring(inicioValor, finValor);
                    // Si es HechoAlreadyRequested, devolver un mensaje más amigable
                    if ("HechoAlreadyRequested".equals(errorName)) {
                        return "¡El hecho ya ha sido solicitado para eliminar!";
                    }
                    return errorName;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al extraer mensaje de error del responseBody: " + e.getMessage());
        }
        
        return null;
    }

    @Override
    public Mono<Void> crearSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        return webClientDinamica.post()
                .uri("/1/solicitudes")
                .bodyValue(solicitudDeModificacionDTO)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> System.err.println("Error al crear solicitud de modificacion " + e.getMessage()));
    }

}
*/