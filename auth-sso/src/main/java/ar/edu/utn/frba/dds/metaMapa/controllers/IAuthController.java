package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface IAuthController {
    ResponseEntity<AuthResponseDTO> login(Map<String, String> credentials);
    ResponseEntity<AuthResponseDTO> ssoLogin(Map<String, String> credentials);
    ResponseEntity<TokenResponse> refresh(RefreshTokenDTO refreshToken);
    ResponseEntity<UserRegisterOutputDTO> signUp(UserRegisterInputDTO inputData);
}
