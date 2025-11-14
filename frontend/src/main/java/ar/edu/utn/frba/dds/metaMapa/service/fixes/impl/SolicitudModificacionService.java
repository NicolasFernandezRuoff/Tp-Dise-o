package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.stream.Collectors;

@Service("solicitudesServiceFixes")
public class SolicitudModificacionService implements ISolicitudesService {
    
    private final WebClient webClientAgregador;
    private final WebClient webClientDinamica;
    private final IContribuyenteService contribuyenteService;
    private final Long idFuenteDinamica;

    public SolicitudModificacionService(
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica,
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            IContribuyenteService contribuyenteService) {
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
        this.contribuyenteService = contribuyenteService;
        this.idFuenteDinamica = idFuenteDinamica;
    }

    @Override
    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion() {
        System.out.println("=== [SOLICITUDES SERVICE FIXES] Obtener Solicitudes Eliminación ===");
        
        List<SolicitudDeEliminacionDTO> solicitudes = webClientAgregador.get()
                .uri("/solicitudes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SolicitudDeEliminacionDTO>>() {})
                .block();
        
        if (solicitudes == null) {
            return List.of();
        }
        
        return solicitudes.stream()
                .map(solicitud -> {
                    Long idContribuyente = solicitud.getIdContribuyente();
                    if (idContribuyente != null) {
                        try {
                            var contribuyente = contribuyenteService.obtenerContribuyente(idContribuyente).block();
                            if (contribuyente != null) {
                                solicitud.setContribuyente(contribuyente);
                            }
                        } catch (Exception e) {
                            System.err.println("Error al obtener contribuyente ID=" + idContribuyente + ": " + e.getMessage());
                        }
                    }
                    return solicitud;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(Long idContribuyente) {
        List<SolicitudDeModificacionDTO> solicitudes = webClientDinamica.get()
                .uri("/1/solicitudes/contribuyente/{idContribuyente}", idContribuyente)
                .retrieve()
                .bodyToFlux(SolicitudDeModificacionDTO.class)
                .collectList()
                .block();
        
        if (solicitudes == null) {
            return List.of();
        }
        
        return solicitudes.stream()
                .map(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
                    if (idContrib != null) {
                        try {
                            var contribuyente = contribuyenteService.obtenerContribuyente(idContrib).block();
                            if (contribuyente != null) {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                            }
                        } catch (Exception e) {
                            System.err.println("Error al obtener contribuyente: " + e.getMessage());
                        }
                    }
                    return solicitud;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SolicitudDeModificacionDTO> obtenerTodasLasSolicitudes(Long idAdministrador) {
        List<SolicitudDeModificacionDTO> solicitudes = webClientDinamica.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/1/solicitudes")
                        .queryParam("idAdministrador", idAdministrador)
                        .build())
                .retrieve()
                .bodyToFlux(SolicitudDeModificacionDTO.class)
                .collectList()
                .block();
        
        if (solicitudes == null) {
            return List.of();
        }
        
        return solicitudes.stream()
                .map(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
                    if (idContrib != null) {
                        try {
                            var contribuyente = contribuyenteService.obtenerContribuyente(idContrib).block();
                            if (contribuyente != null) {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                            }
                        } catch (Exception e) {
                            System.err.println("Error al obtener contribuyente: " + e.getMessage());
                        }
                    }
                    return solicitud;
                })
                .collect(Collectors.toList());
    }

    @Override
    public SolicitudDeModificacionDTO buscarSolicitudPorId(Long idSolicitud, Long idContribuyente) {
        SolicitudDeModificacionDTO solicitud = webClientDinamica.get()
                .uri("/1/solicitudes/{id}/contribuyente/{idContribuyente}", idSolicitud, idContribuyente)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .block();
        
        if (solicitud != null) {
            Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
            if (idContrib != null) {
                try {
                    var contribuyente = contribuyenteService.obtenerContribuyente(idContrib).block();
                    if (contribuyente != null) {
                        solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                    }
                } catch (Exception e) {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                }
            }
        }
        
        return solicitud;
    }

    @Override
    public SolicitudDeModificacionDTO buscarSolicitudPorIdComoAdmin(Long idSolicitud, Long idAdministrador) {
        SolicitudDeModificacionDTO solicitud = webClientDinamica.get()
                .uri("/1/solicitudes/{id}?idAdministrador={idAdministrador}", idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .block();
        
        if (solicitud != null) {
            Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
            if (idContrib != null) {
                try {
                    var contribuyente = contribuyenteService.obtenerContribuyente(idContrib).block();
                    if (contribuyente != null) {
                        solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                    }
                } catch (Exception e) {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                }
            }
        }
        
        return solicitud;
    }

    @Override
    public SolicitudDeEliminacionDTO buscarSolicitudPorIdEliminacion(Long idSolicitud) {
        SolicitudDeEliminacionDTO solicitud = webClientAgregador.get()
                .uri("/solicitudes/{id}", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .block();
        
        if (solicitud != null) {
            Long idContribuyente = solicitud.getIdContribuyente();
            if (idContribuyente != null) {
                try {
                    var contribuyente = contribuyenteService.obtenerContribuyente(idContribuyente).block();
                    if (contribuyente != null) {
                        solicitud.setContribuyente(contribuyente);
                    }
                } catch (Exception e) {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                }
            }
        }
        
        return solicitud;
    }

    @Override
    public SolicitudDeModificacionDTO aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/aceptacion?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .block();
    }

    @Override
    public SolicitudDeModificacionDTO rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/rechazo?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .block();
    }

    @Override
    public SolicitudDeModificacionDTO aceptarConSugerencia(Long idFuente, Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/sugerencia?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .bodyValue(solicitudSugerida)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .block();
    }

    @Override
    public SolicitudDeModificacionDTO aprobarSolicitudEliminacion(Long idSolicitud) {
        webClientAgregador.patch()
                .uri("/solicitudes/{idSolicitud}/aceptacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .block();
        
        return null;
    }

    @Override
    public SolicitudDeModificacionDTO rechazarSolicitudEliminacion(Long idSolicitud) {
        webClientAgregador.patch()
                .uri("/solicitudes/{idSolicitud}/cancelacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .block();
        
        return null;
    }

    @Override
    public SolicitudDeEliminacionDTO crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO) {
        try {
            return webClientAgregador.post()
                    .uri("/solicitudes")
                    .bodyValue(solicitudDeEliminacionDTO)
                    .retrieve()
                    .bodyToMono(SolicitudDeEliminacionDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            String responseBody = e.getResponseBodyAsString();
            
            if (responseBody != null && (responseBody.contains("RECHAZADO_SPAM") || responseBody.contains("RECHAZADA_SPAM") || responseBody.contains("spam"))) {
                throw new RuntimeException("La solicitud fue rechazada automáticamente por detección de spam. Por favor, verifica el contenido del motivo de eliminación.");
            }
            
            if (e.getStatusCode().value() == 400) {
                String mensajeError = extraerMensajeError(responseBody);
                if (mensajeError != null && !mensajeError.isEmpty()) {
                    throw new RuntimeException(mensajeError);
                }
                throw new RuntimeException("Error al crear solicitud: " + responseBody);
            }
            
            throw new RuntimeException("Error al crear solicitud: " + e.getMessage());
        }
    }

    @Override
    public void crearSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        webClientDinamica.post()
                .uri("/1/solicitudes")
                .bodyValue(solicitudDeModificacionDTO)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
    
    private String extraerMensajeError(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return null;
        }
        
        try {
            if (responseBody.contains("\"msg\"")) {
                int inicioMsg = responseBody.indexOf("\"msg\"");
                int inicioValor = responseBody.indexOf("\"", inicioMsg + 5) + 1;
                int finValor = responseBody.indexOf("\"", inicioValor);
                if (finValor > inicioValor) {
                    return responseBody.substring(inicioValor, finValor);
                }
            }
            if (responseBody.contains("\"errorName\"")) {
                int inicioErrorName = responseBody.indexOf("\"errorName\"");
                int inicioValor = responseBody.indexOf("\"", inicioErrorName + 10) + 1;
                int finValor = responseBody.indexOf("\"", inicioValor);
                if (finValor > inicioValor) {
                    String errorName = responseBody.substring(inicioValor, finValor);
                    if ("HechoAlreadyRequested".equals(errorName)) {
                        return "¡El hecho ya ha sido solicitado para eliminar!";
                    }
                    return errorName;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al extraer mensaje de error: " + e.getMessage());
        }
        
        return null;
    }
}
