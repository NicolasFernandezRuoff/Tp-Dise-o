package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("solicitudesServiceFixes")
public class SolicitudModificacionService implements ISolicitudesService {
    
    private final WebApiCallerService webApiCallerService;
    private final IContribuyenteService contribuyenteService;
    private final Long idFuenteDinamica;
    private final String dinamicaGatewayPath;
    private final String agregacionGatewayPath;

    public SolicitudModificacionService(
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            @Value("${gateway.service.url}") String gatewayBaseUrl,
            WebApiCallerService webApiCallerService,
            IContribuyenteService contribuyenteService) {
        this.webApiCallerService = webApiCallerService;
        this.contribuyenteService = contribuyenteService;
        this.idFuenteDinamica = idFuenteDinamica;
        // Las rutas son relativas al gateway base URL
        this.dinamicaGatewayPath = "/api/dinamicas/fuentes";
        this.agregacionGatewayPath = "/api/agregacion";
    }

    @Override
    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion() {
        System.out.println("=== [SOLICITUDES SERVICE FIXES] Obtener Solicitudes Eliminación ===");
        
        String url = agregacionGatewayPath + "/solicitudes";
        System.out.println("  - URL: " + url);
        
        // Usar getListPublic porque el endpoint del agregador está configurado como público
        List<SolicitudDeEliminacionDTO> solicitudes = webApiCallerService.getListPublic(url, SolicitudDeEliminacionDTO.class);
        
        System.out.println("  - Solicitudes recibidas del agregador: " + (solicitudes != null ? solicitudes.size() : 0));
        
        if (solicitudes == null) {
            return List.of();
        }
        
        if (solicitudes != null && !solicitudes.isEmpty()) {
            System.out.println("  - Detalles de cada solicitud recibida:");
            solicitudes.forEach(s -> {
                System.out.println("    Solicitud ID=" + s.getIdSolicitud() + 
                                 ", idContribuyente=" + s.getIdContribuyente() + 
                                 ", idHecho=" + s.getIdHecho() +
                                 ", estado=" + (s.getEstadoReciente() != null ? s.getEstadoReciente().getEstado() : "null"));
            });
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
    public List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacionPorAdmin(Long idAdmin) {
        System.out.println("=== [SOLICITUDES SERVICE FIXES] Obtener Solicitudes Eliminación por Admin ===");
        System.out.println("  - ID Admin: " + idAdmin);
        
        String url = agregacionGatewayPath + "/solicitudes/admin/" + idAdmin;
        System.out.println("  - URL: " + url);
        
        List<SolicitudDeEliminacionDTO> solicitudes = webApiCallerService.getList(url, SolicitudDeEliminacionDTO.class);
        
        System.out.println("  - Solicitudes recibidas del agregador: " + (solicitudes != null ? solicitudes.size() : 0));
        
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
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes/contribuyente/" + idContribuyente;
        List<SolicitudDeModificacionDTO> solicitudes = webApiCallerService.getList(url, SolicitudDeModificacionDTO.class);
        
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
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes?idAdministrador=" + idAdministrador;
        System.out.println("=== [obtenerTodasLasSolicitudes - PARA MIS-SOLICITUDES ADMIN] ===");
        System.out.println("  - dinamicaGatewayPath: " + dinamicaGatewayPath);
        System.out.println("  - idFuenteDinamica: " + idFuenteDinamica);
        System.out.println("  - idAdministrador: " + idAdministrador);
        System.out.println("  - URL construida: " + url);
        System.out.println("  - Llamando a webApiCallerService.getList()...");
        
        List<SolicitudDeModificacionDTO> solicitudes = webApiCallerService.getList(url, SolicitudDeModificacionDTO.class);
        
        System.out.println("  - Solicitudes recibidas: " + (solicitudes != null ? solicitudes.size() : "null"));
        
        if (solicitudes == null) {
            return List.of();
        }
        
        // Filtrar solo las solicitudes que ya fueron gestionadas (no pendientes)
        // En "mis-solicitudes" del administrador solo deben aparecer las que ya gestionó
        List<SolicitudDeModificacionDTO> solicitudesGestionadas = solicitudes.stream()
                .filter(solicitud -> {
                    // Solo incluir solicitudes que NO están pendientes
                    boolean esGestionada = solicitud.getEstado() != null 
                            && solicitud.getEstado().name() != null
                            && !solicitud.getEstado().name().equals("PENDIENTE");
                    if (!esGestionada) {
                        System.out.println("  - Filtrando solicitud ID=" + solicitud.getIdModificacion() + " porque está PENDIENTE");
                    }
                    return esGestionada;
                })
                .collect(Collectors.toList());
        
        System.out.println("  - Solicitudes gestionadas (no pendientes): " + solicitudesGestionadas.size());
        
        return solicitudesGestionadas.stream()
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
    public List<SolicitudDeModificacionDTO> obtenerSolicitudesPendientesParaGestionar(Long idAdministrador) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes?idAdministrador=" + idAdministrador;
        System.out.println("=== [obtenerSolicitudesPendientesParaGestionar - PARA /PENDIENTES] ===");
        System.out.println("  - dinamicaGatewayPath: " + dinamicaGatewayPath);
        System.out.println("  - idFuenteDinamica: " + idFuenteDinamica);
        System.out.println("  - idAdministrador: " + idAdministrador);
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
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes/" + idSolicitud + "/contribuyente/" + idContribuyente;
        SolicitudDeModificacionDTO solicitud = webApiCallerService.get(url, SolicitudDeModificacionDTO.class);
        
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
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/solicitudes/" + idSolicitud + "?idAdministrador=" + idAdministrador;
        SolicitudDeModificacionDTO solicitud = webApiCallerService.get(url, SolicitudDeModificacionDTO.class);
        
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
            return webApiCallerService.post(url, solicitudDeEliminacionDTO, SolicitudDeEliminacionDTO.class);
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
