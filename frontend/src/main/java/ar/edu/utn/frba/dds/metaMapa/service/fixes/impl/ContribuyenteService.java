package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service("contribuyenteServiceFixes")
public class ContribuyenteService implements IContribuyenteService {
    private static final Logger logger = LoggerFactory.getLogger(ContribuyenteService.class);
    private final WebApiCallerService webApiCallerService;
    private final String dinamicaGatewayPath;

    public ContribuyenteService(
            @Value("${gateway.service.url}") String gatewayBaseUrl,
            WebApiCallerService webApiCallerService
    ) {
        this.webApiCallerService = webApiCallerService;
        // Las rutas son relativas al gateway base URL
        this.dinamicaGatewayPath = "/api/dinamicas/fuentes";
        logger.info("ContribuyenteService inicializado con gateway URL: {}", gatewayBaseUrl);
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyente(Long idContribuyente) {
        String url = dinamicaGatewayPath + "/contribuyentes/id/" + idContribuyente;
        logger.info("Obteniendo contribuyente por ID: {} desde gateway: {}", idContribuyente, url);
        
        try {
            ContribuyenteDTO dto = webApiCallerService.get(url, ContribuyenteDTO.class);
            if (dto != null) {
                logger.info("Contribuyente obtenido exitosamente: ID={}", dto.getIdContribuyente());
                return Mono.just(dto);
            } else {
                logger.warn("Contribuyente no encontrado para ID={}", idContribuyente);
                return Mono.empty();
            }
        } catch (Exception e) {
            logger.error("Error al obtener contribuyente ID={}: {}", idContribuyente, e.getMessage(), e);
            return Mono.empty();
        }
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyentePorEmail(String email) {
        String url = dinamicaGatewayPath + "/contribuyentes/email/" + email;
        logger.info("Obteniendo contribuyente por email: {} desde gateway: {}", email, url);
        
        try {
            ContribuyenteDTO dto = webApiCallerService.get(url, ContribuyenteDTO.class);
            if (dto != null) {
                logger.info("Contribuyente encontrado: ID={}, Email={}", dto.getIdContribuyente(), dto.getEmail());
                return Mono.just(dto);
            } else {
                logger.warn("Contribuyente no encontrado para email={}", email);
                return Mono.empty();
            }
        } catch (Exception e) {
            logger.warn("Error al buscar contribuyente con email={}: {}", email, e.getMessage());
            logger.debug("Detalles del error:", e);
            return Mono.empty();
        }
    }

    @Override
    public Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente) {
        String url = dinamicaGatewayPath + "/contribuyentes";
        logger.info("=== CREANDO CONTRIBUYENTE EN DINÁMICAS ===");
        logger.info("URL gateway: {}", url);
        logger.info("Email: {}", contribuyente.getEmail());
        logger.info("Nombre: {}", contribuyente.getNombre());
        logger.info("Apellido: {}", contribuyente.getApellido());
        logger.info("Rol: {}", contribuyente.getRol());
        logger.info("DTO completo: {}", contribuyente);
        
        // Verificar si el usuario ya existe antes de intentar crearlo
        return obtenerContribuyentePorEmail(contribuyente.getEmail())
                .flatMap(usuarioExistente -> {
                    logger.warn("El usuario con email {} ya existe (ID: {})", 
                        contribuyente.getEmail(), usuarioExistente.getIdContribuyente());
                    return Mono.<ContribuyenteDTO>error(new UsuarioYaExisteException(
                        "El usuario con el email " + contribuyente.getEmail() + " ya existe"));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    try {
                        // Si no existe, intentar crearlo
                        ContribuyenteDTO dto = webApiCallerService.post(url, contribuyente, ContribuyenteDTO.class);
                        if (dto != null) {
                            logger.info("=== CONTRIBUYENTE CREADO EXITOSAMENTE ===");
                            logger.info("ID asignado: {}", dto.getIdContribuyente());
                            logger.info("Email: {}", dto.getEmail());
                            return Mono.just(dto);
                        } else {
                            logger.warn("Respuesta null al crear contribuyente");
                            return Mono.error(new RuntimeException("Error al crear contribuyente: respuesta null"));
                        }
                    } catch (RuntimeException e) {
                        logger.error("=== ERROR AL CREAR CONTRIBUYENTE ===");
                        logger.error("Mensaje: {}", e.getMessage());
                        
                        // Detectar si es un error de usuario duplicado
                        String mensaje = e.getMessage().toLowerCase();
                        if (mensaje.contains("ya existe") || 
                            mensaje.contains("duplicate") || 
                            mensaje.contains("already exists") ||
                            mensaje.contains("did not return a unique result") ||
                            mensaje.contains("incorrectresultsizedataaccessexception") ||
                            mensaje.contains("nonuniqueresultexception")) {
                            return Mono.error(new UsuarioYaExisteException(
                                "El usuario con el email " + contribuyente.getEmail() + " ya existe", e));
                        }
                        
                        return Mono.error(new RuntimeException("Error al crear contribuyente en dinámicas: " + e.getMessage(), e));
                    }
                }));
    }
}

