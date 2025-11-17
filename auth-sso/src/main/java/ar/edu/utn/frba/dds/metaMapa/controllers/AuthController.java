package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailAlreadyExistsException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.services.impl.LoginService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ILoginService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRegisterService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IUserService;
import ar.edu.utn.frba.dds.metaMapa.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/auth")
public class AuthController implements IAuthController {
    private final ILoginService loginService;
    private final IRegisterService registerService;
    private final IUserService userService;
    private final JwtUtil jwtUtil;
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    public AuthController(LoginService loginService,
                          IUserService userService,
                          IRegisterService registerService,
                          JwtUtil jwtUtil) {
        this.loginService = loginService;
        this.userService = userService;
        this.registerService = registerService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @PostMapping("/register")
    public ResponseEntity<UserRegisterOutputDTO> signUp(@Valid @RequestBody UserRegisterInputDTO inputData) {
        UserRegisterOutputDTO outputDTO = this.registerService.register(inputData);
        return ResponseEntity.status(HttpStatus.CREATED).body(outputDTO);
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");

            Usuario user = loginService.authenticateUser(email, password);
            String token = jwtUtil.generarAccessToken(email, user.getRol().toString(), user.getNombre(), user.getApellido());
            String refreshToken = jwtUtil.generarRefreshToken(email);

            AuthResponseDTO authResponseDTO = AuthResponseDTO.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .build();

            log.info("El usuario de email {} está loggeado. El token generado es {}", email, token);
            return ResponseEntity.ok(authResponseDTO);
        } catch (EmailNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidPasswordException e) {
            System.out.println("Se, petee");
            return ResponseEntity.badRequest().build();
        }
    }

    @Override
    @PostMapping("/sso/login")
    public ResponseEntity<AuthResponseDTO> ssoLogin(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            
            if (email == null || email.isEmpty()) {
                log.warn("Intento de login SSO sin email");
                return ResponseEntity.badRequest().build();
            }

            // Validar que el usuario existe (sin validar password)
            Usuario user = userService.findIfExistUserByEmail(email);
            
            // Generar tokens JWT igual que en el login tradicional
            String token = jwtUtil.generarAccessToken(email, user.getRol().toString(), user.getNombre(), user.getApellido());
            String refreshToken = jwtUtil.generarRefreshToken(email);

            AuthResponseDTO authResponseDTO = AuthResponseDTO.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .build();

            log.info("El usuario de email {} está loggeado por SSO. El token generado es {}", email, token);
            return ResponseEntity.ok(authResponseDTO);
        } catch (EmailNotFoundException e) {
            log.warn("Intento de login SSO con email no encontrado: {}", credentials.get("email"));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error inesperado en login SSO: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshTokenDTO refreshToken) {
        // En el código que pasó eze, se obtiene el sujeto que se asignó al refresh
        try {
            String email = jwtUtil.validarToken(refreshToken.getRefreshToken());

            // Obtenemos los claims del refresh para validar si es de tipo refresh
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(jwtUtil.getKey())
                    .build()
                    .parseClaimsJws(refreshToken.getRefreshToken())
                    .getBody();

            if (!"refresh".equals(claims.get("type"))) return ResponseEntity.badRequest().build();

            Usuario user = userService.findIfExistUserByEmail(email);

            // Generamos nuevo token
            String newAccessToken = jwtUtil.generarAccessToken(email, user.getRol().toString(), user.getNombre(), user.getApellido());
            TokenResponse response = new TokenResponse(newAccessToken, refreshToken.getRefreshToken());

            return ResponseEntity.ok(response);
        } catch(Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/rol")
    public ResponseEntity<Rol> getUserRol(Authentication authentication) {
        try {
            // Gracias al SecurityConfig y el Filter tenemos el rol en authentication
            String rolCompleto = authentication.getAuthorities().stream()
                    .findFirst() // agarramos el rol q es unico
                    .map(GrantedAuthority::getAuthority) // lo pasamos a string
                    .orElseThrow(() -> new Exception("El usuario no tiene un rol asignado"));

            // Le sacamos el ROLE_
            String rolString = rolCompleto.substring(5);
            Rol response = Rol.valueOf(rolString.toUpperCase());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al obtener rol desde el SecurityContext (Authentication)", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users/email")
    public UserRegisterOutputDTO getUserByEmail(@RequestParam String email){
        return this.userService.findUserByEmailToDTO(email);
    }

    @GetMapping("/users/{id}")
    public UserRegisterOutputDTO getUserById(@PathVariable Long id){
        return this.userService.findUserByIdToDTO(id);
    }

    @PostMapping("/sso/register")
    public ResponseEntity<UserRegisterOutputDTO> registerSSO(@RequestBody Map<String, String> userData) {
        try {
            String email = userData.get("email");
            String nombre = userData.get("nombre");
            String apellido = userData.get("apellido");
            
            if (email == null || email.isEmpty()) {
                log.warn("Intento de registro SSO sin email");
                return ResponseEntity.badRequest().build();
            }
            
            UserRegisterOutputDTO outputDTO = this.registerService.registerSSO(
                    email,
                    nombre != null ? nombre : "Usuario",
                    apellido != null ? apellido : "SSO"
            );
            
            log.info("Usuario SSO registrado exitosamente: {}", email);
            return ResponseEntity.status(HttpStatus.CREATED).body(outputDTO);
        } catch (EmailAlreadyExistsException e) {
            log.warn("Intento de registro SSO con email ya existente: {}", userData.get("email"));
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Error inesperado en registro SSO: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


}
