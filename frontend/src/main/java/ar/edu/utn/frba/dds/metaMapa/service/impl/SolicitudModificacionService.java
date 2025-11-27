package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("solicitudesServiceFixes")
public class SolicitudModificacionService implements ISolicitudesService {
    
    private final WebApiCallerService webApiCallerService;
    private final Long idFuenteDinamica;
    private final String dinamicaGatewayPath;
    private final String agregacionGatewayPath;

    public SolicitudModificacionService(
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
        this.idFuenteDinamica = idFuenteDinamica;
        this.dinamicaGatewayPath = "/api/dinamicas/fuentes";
        this.agregacionGatewayPath = "/api/agregacion";
    }

    @Override
    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacionDe(Long idUsuario) {
        System.out.println("=== [SOLICITUDES SERVICE FIXES] Obtener Solicitudes Eliminación ===");
        String url = agregacionGatewayPath + "/usuarios/" + idUsuario + "/solicitudes";
        System.out.println("  - URL: " + url);

        List<SolicitudDeEliminacionDTO> solicitudes = webApiCallerService.getList(url, SolicitudDeEliminacionDTO.class);
        System.out.println("  - Solicitudes recibidas del agregador: " + (solicitudes != null ? solicitudes.size() : 0));
        
        if (solicitudes == null) {
            return List.of();
        }

        return solicitudes;
    }

    @Override
    public List<SolicitudDeEliminacionDTO> obtenerTodaSolicitudEliminacionPendiente() {
        String url = agregacionGatewayPath + "/usuarios" + "/solicitudes-pendientes";
        return webApiCallerService.getList(url, SolicitudDeEliminacionDTO.class);
    }

    @Override
    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacionGestionadasPor(Long idAdministrador) {
        System.out.println("=== [SOLICITUDES SERVICE] Obtener Solicitudes Eliminación Gestionadas Por " + idAdministrador+ "===");
        String url = agregacionGatewayPath + "/usuarios/" + idAdministrador + "/solicitudes-gestionadas";
        return webApiCallerService.getList(url, SolicitudDeEliminacionDTO.class);
    }

    @Override
    public List<SolicitudDeModificacionDTO> obtenerSolicitudesDeModificacionDe(Long idUsuario) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes" +  "/contribuyente/" + idUsuario;
        System.out.println("=== [obtenerSolicitudesDeModificacionDe - PARA MIS-SOLICITUDES] ===");
        System.out.println("  - dinamicaGatewayPath: " + dinamicaGatewayPath);
        System.out.println("  - idFuenteDinamica: " + idFuenteDinamica);
        System.out.println("  - URL construida: " + url);
        System.out.println("  - Llamando a webApiCallerService.getList()...");

        return getSolicitudDeModificacionDTOS(url);
    }

    @Override
    public List<SolicitudDeModificacionDTO> obtenerSolicitudesModificacionGestionadasPor(Long idAdministrador) {
        System.out.println("=== [SOLICITUDES SERVICE] Obtener Solicitudes Modificación Gestionadas Por " + idAdministrador+ "===");
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/usuarios/" + idAdministrador + "/solicitudes-gestionadas";
        return getSolicitudDeModificacionDTOS(url);
    }

    @NotNull
    private List<SolicitudDeModificacionDTO> getSolicitudDeModificacionDTOS(String url) {
        List<SolicitudDeModificacionDTO> solis = webApiCallerService.getList(url, SolicitudDeModificacionDTO.class);
        System.out.println("  - Solicitudes recibidas: " + (solis != null ? solis.size() : "null"));
        if (solis == null) {
            return List.of();
        }
        return solis;
    }

    @Override
    public List<SolicitudDeModificacionDTO> obtenerTodaSolicitudModificacionPendiente() {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes";
        System.out.println("=== [obtenerSolicitudesPendientesParaGestionar - PARA /PENDIENTES] ===");
        System.out.println("  - dinamicaGatewayPath: " + dinamicaGatewayPath);
        System.out.println("  - idFuenteDinamica: " + idFuenteDinamica);

        System.out.println("  - URL construida: " + url);
        
        List<SolicitudDeModificacionDTO> solicitudes = webApiCallerService.getList(url, SolicitudDeModificacionDTO.class);
        
        System.out.println("  - Solicitudes recibidas: " + (solicitudes != null ? solicitudes.size() : "null"));
        
        if (solicitudes == null) {
            return List.of();
        }
        
        // NO filtrar - devolver todas las solicitudes (incluyendo pendientes)
        // Este método es para la página de gestión donde el admin VE y GESTIONA las pendientes
        return solicitudes.stream()
                .map(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();
                    return solicitud;
                })
                .collect(Collectors.toList());
    }

    @Override
    public SolicitudDeModificacionDTO buscarSolicitudPorId(Long idSolicitud, Long idContribuyente) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes/" + idSolicitud + "/contribuyente/" + idContribuyente;
        return webApiCallerService.get(url, SolicitudDeModificacionDTO.class);
    }

    @Override
    public SolicitudDeModificacionDTO buscarSolicitudPorIdComoAdmin(Long idSolicitud, Long idAdministrador) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes/" + idSolicitud + "?idAdministrador=" + idAdministrador;
        return webApiCallerService.get(url, SolicitudDeModificacionDTO.class);
    }

    @Override
    public SolicitudDeEliminacionDTO buscarSolicitudPorIdEliminacion(Long idSolicitud) {
        String url = agregacionGatewayPath + "/solicitudes/" + idSolicitud;
        
        // Usar getPublic porque el endpoint del agregador está configurado como público
        SolicitudDeEliminacionDTO solicitud = null;
        try {
            solicitud = webApiCallerService.getPublic(url, SolicitudDeEliminacionDTO.class);
        } catch (Exception e) {
            System.err.println("Error al buscar solicitud de eliminación: " + e.getMessage());
            return null;
        }
        
        if (solicitud != null) {
            Long idContribuyente = solicitud.getIdContribuyente();
        }
        
        return solicitud;
    }

    @Override
    public SolicitudDeModificacionDTO aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        String url = dinamicaGatewayPath + "/" + idFuente + "/solicitudes/" + idSolicitud + "/aceptacion?idAdministrador=" + idAdministrador;
        return webApiCallerService.post(url, null, SolicitudDeModificacionDTO.class);
    }

    @Override
    public SolicitudDeModificacionDTO rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        String url = dinamicaGatewayPath + "/" + idFuente + "/solicitudes/" + idSolicitud + "/rechazo?idAdministrador=" + idAdministrador;
        return webApiCallerService.post(url, null, SolicitudDeModificacionDTO.class);
    }

    @Override
    public SolicitudDeModificacionDTO aceptarConSugerencia(Long idFuente, Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida) {
        String url = dinamicaGatewayPath + "/" + idFuente + "/solicitudes/" + idSolicitud + "/sugerencia?idAdministrador=" + idAdministrador;
        return webApiCallerService.post(url, solicitudSugerida, SolicitudDeModificacionDTO.class);
    }

    @Override
    public SolicitudDeModificacionDTO aprobarSolicitudEliminacion(Long idSolicitud, Long idAdmin) {
        String url = agregacionGatewayPath + "/solicitudes/" + idSolicitud + "/aceptacion";
        webApiCallerService.patch(url, null, SolicitudDeEliminacionDTO.class);
        return null;
    }

    @Override
    public SolicitudDeModificacionDTO rechazarSolicitudEliminacion(Long idSolicitud, Long idAdmin) {
        String url = agregacionGatewayPath + "/solicitudes/" + idSolicitud + "/cancelacion";
        webApiCallerService.patch(url, null, SolicitudDeEliminacionDTO.class);
        return null;
    }

    @Override
    public SolicitudDeEliminacionDTO crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO) {
        try {
            String url = agregacionGatewayPath + "/solicitudes";
            return webApiCallerService.postPublic(url, solicitudDeEliminacionDTO, SolicitudDeEliminacionDTO.class);
        } catch (RuntimeException e) {
            String message = e.getMessage();
            
            if (message != null && (message.contains("RECHAZADO_SPAM") || message.contains("RECHAZADA_SPAM") || message.contains("spam"))) {
                throw new RuntimeException("La solicitud fue rechazada automáticamente por detección de spam. Por favor, verifica el contenido del motivo de eliminación.");
            }
            
            if (message != null && message.contains("400")) {
                String mensajeError = extraerMensajeError(message);
                if (mensajeError != null && !mensajeError.isEmpty()) {
                    throw new RuntimeException(mensajeError);
                }
                throw new RuntimeException("Error al crear solicitud: " + message);
            }
            
            throw e;
        }
    }

    @Override
    public void crearSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes";
        webApiCallerService.post(url, solicitudDeModificacionDTO, Void.class);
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
