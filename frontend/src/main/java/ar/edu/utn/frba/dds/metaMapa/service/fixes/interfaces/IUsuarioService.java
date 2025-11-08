package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserLoginDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;

public interface IUsuarioService {
    UserRegisterDTO registrarUsuario(UserRegisterDTO user);
    AuthResponseDTO loginUsuario(String email, String password);
    Rol getRolBy(String accessToken);
}
