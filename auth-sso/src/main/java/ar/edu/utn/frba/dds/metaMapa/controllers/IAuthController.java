package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.RefreshTokenDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.TokenResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

public interface IAuthController {
    ResponseEntity<AuthResponseDTO> login(Map<String, String> credentials);
    ResponseEntity<TokenResponse> refresh(@RequestBody RefreshTokenDTO refreshToken);
}
