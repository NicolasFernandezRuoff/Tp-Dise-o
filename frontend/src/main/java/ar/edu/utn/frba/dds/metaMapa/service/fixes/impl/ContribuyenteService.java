package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service("contribuyenteServiceFixes")
public class ContribuyenteService implements IContribuyenteService {
    private static final Logger logger = LoggerFactory.getLogger(ContribuyenteService.class);
    private final WebApiCallerService webApiCallerService;
    private final IUsuarioService usuarioService;
    private final String dinamicaGatewayPath;

    public ContribuyenteService(
            @Value("${gateway.service.url}") String gatewayBaseUrl,
            WebApiCallerService webApiCallerService,
            IUsuarioService usuarioService
    ) {
        this.webApiCallerService = webApiCallerService;
        this.usuarioService = usuarioService;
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
        logger.info("=== [CONTRIBUYENTE SERVICE] Obteniendo contribuyente por email: {} ===", email);
        
        // PASO 1: Obtener usuario desde auth-sso (fuente de verdad)
        UserRegisterDTO usuarioAuthSSO;
        try {
            logger.info("  - Buscando usuario en auth-sso...");
            usuarioAuthSSO = usuarioService.obtenerUsuarioPorEmail(email);
            
            if (usuarioAuthSSO == null) {
                logger.warn("  - Usuario no encontrado en auth-sso para email={}", email);
                return Mono.empty();
            }
            
            logger.info("  - Usuario encontrado en auth-sso: ID={}, Email={}", usuarioAuthSSO.getId(), usuarioAuthSSO.getEmail());
        } catch (Exception e) {
            logger.error("  - Error al obtener usuario desde auth-sso: {}", e.getMessage());
            return Mono.empty();
        }
        
        // PASO 2: Verificar si existe en dinámicas.contribuyente
        String urlDinamica = dinamicaGatewayPath + "/contribuyentes/email/" + email;
        logger.info("  - Verificando si existe en dinámicas.contribuyente...");
        
        ContribuyenteDTO contribuyenteDinamica = null;
        try {
            contribuyenteDinamica = webApiCallerService.get(urlDinamica, ContribuyenteDTO.class);
            if (contribuyenteDinamica != null) {
                logger.info("  - Contribuyente encontrado en dinámicas: ID dinámicas={}, Email={}", 
                    contribuyenteDinamica.getIdContribuyente(), contribuyenteDinamica.getEmail());
                
                // FIX CRÍTICO: Usar el ID de auth-sso (fuente de verdad) en lugar del ID de dinámicas
                // Esto asegura consistencia porque los hechos se guardan con el ID de auth-sso
                logger.info("  - Reemplazando ID de dinámicas ({}) con ID de auth-sso ({})", 
                    contribuyenteDinamica.getIdContribuyente(), usuarioAuthSSO.getId());
                contribuyenteDinamica.setIdContribuyente(usuarioAuthSSO.getId());
                
                return Mono.just(contribuyenteDinamica);
            }
        } catch (Exception e) {
            logger.info("  - Contribuyente NO existe en dinámicas (esto es normal si es nuevo usuario)");
        }
        
        // PASO 3: Si no existe en dinámicas, crearlo allí
        logger.info("  - Creando contribuyente en dinámicas.contribuyente...");
        try {
            ContribuyenteDTO nuevoContribuyente = new ContribuyenteDTO();
            // CRÍTICO: Asignar el ID de auth-sso (fuente de verdad)
            nuevoContribuyente.setIdContribuyente(usuarioAuthSSO.getId());
            nuevoContribuyente.setEmail(usuarioAuthSSO.getEmail());
            nuevoContribuyente.setNombre(usuarioAuthSSO.getNombre() != null ? usuarioAuthSSO.getNombre() : "Usuario");
            nuevoContribuyente.setApellido(usuarioAuthSSO.getApellido() != null ? usuarioAuthSSO.getApellido() : "SSO");
            
            // CRÍTICO: Sincronizar el rol desde auth-sso
            Rol rol = Rol.CONTRIBUYENTE; // Por defecto
            if (usuarioAuthSSO.getRol() != null) {
                try {
                    rol = Rol.valueOf(usuarioAuthSSO.getRol().toUpperCase());
                } catch (IllegalArgumentException e) {
                    logger.warn("  - Rol desconocido en auth-sso: {}, usando CONTRIBUYENTE", usuarioAuthSSO.getRol());
                }
            }
            nuevoContribuyente.setRol(rol);
            logger.info("  - Rol sincronizado desde auth-sso: {} -> {}", usuarioAuthSSO.getRol(), rol);
            
            String urlCrear = dinamicaGatewayPath + "/contribuyentes";
            ContribuyenteDTO creado = webApiCallerService.post(urlCrear, nuevoContribuyente, ContribuyenteDTO.class);
            
            if (creado != null) {
                logger.info("  - Contribuyente creado exitosamente en dinámicas: ID={}, Email={}", 
                    creado.getIdContribuyente(), creado.getEmail());
                return Mono.just(creado);
            } else {
                logger.error("  - Error: La creación retornó null");
                return Mono.empty();
            }
        } catch (Exception e) {
            logger.error("  - Error al crear contribuyente en dinámicas: {}", e.getMessage());
            logger.debug("Detalles del error:", e);
            
            // Si falla por duplicado, intentar obtenerlo nuevamente
            if (e.getMessage() != null && (
                e.getMessage().contains("ya existe") || 
                e.getMessage().contains("duplicate") ||
                e.getMessage().contains("already exists"))) {
                logger.info("  - El contribuyente ya existía, obteniéndolo nuevamente...");
                try {
                    ContribuyenteDTO existente = webApiCallerService.get(urlDinamica, ContribuyenteDTO.class);
                    if (existente != null) {
                        logger.info("  - Contribuyente obtenido después del error de duplicado: ID={}", existente.getIdContribuyente());
                        return Mono.just(existente);
                    }
                } catch (Exception e2) {
                    logger.error("  - Error al obtener contribuyente después del error de duplicado: {}", e2.getMessage());
                }
            }
            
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

