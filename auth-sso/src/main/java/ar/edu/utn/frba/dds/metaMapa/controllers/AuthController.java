package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.services.impl.LoginService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ILoginService;
import ar.edu.utn.frba.dds.metaMapa.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/auth")
public class AuthController implements IAuthController {
    private final ILoginService loginService;
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    public AuthController(LoginService loginService) {
        this.loginService = loginService;
    }

    @Override
    @PostMapping("/register")
    public ResponseEntity<UserRegisterOutputDTO> signUp(@Valid @RequestBody UserRegisterInputDTO inputData) {
        try {

        }
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");
            if(!areValidCredentials(email, password)) return ResponseEntity.badRequest().build();

            Usuario user = loginService.authenticateUser(email, password);
            String token = JwtUtil.generarAccessToken(email, user.getRol().toString(), user.getNombre(), user.getApellido());
            String refreshToken = JwtUtil.generarRefreshToken(email);

            AuthResponseDTO authResponseDTO = AuthResponseDTO.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .build();

            log.info("El usuario de email {} está loggeado. El token generado es {}", email, token);
            return ResponseEntity.ok(authResponseDTO);
        } catch (EmailNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidPasswordException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshTokenDTO refreshToken) {
        // En el código que pasó eze, se obtiene el sujeto que se asignó al refresh
        try {
            String email = JwtUtil.validarToken(refreshToken.getRefreshToken());

            // Obtenemos los claims del refresh para validar si es de tipo refresh
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(JwtUtil.getKey())
                    .build()
                    .parseClaimsJws(refreshToken.getRefreshToken())
                    .getBody();

            if (!"refresh".equals(claims.get("type"))) return ResponseEntity.badRequest().build();

            Usuario user = loginService.findIfExistUserByEmail(email);

            // Generamos nuevo token
            String newAccessToken = JwtUtil.generarAccessToken(email, user.getRol().toString(), user.getNombre(), user.getApellido());
            TokenResponse response = new TokenResponse(newAccessToken, refreshToken.getRefreshToken());

            return ResponseEntity.ok(response);
        } catch(Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private boolean areValidCredentials(String username, String password) {
        return password == null || username == null || username.trim().isEmpty() || password.trim().isEmpty();
    }
}
