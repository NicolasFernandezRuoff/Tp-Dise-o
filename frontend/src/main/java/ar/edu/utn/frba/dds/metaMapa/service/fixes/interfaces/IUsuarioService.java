package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;

public interface IUsuarioService {
    UserRegisterDTO registrarUsuario(UserRegisterDTO user);
    AuthResponseDTO loginUsuario(String email, String password);
    AuthResponseDTO generarTokenParaSSO(String email);
    Rol getRolBy(String accessToken);
    Long obtetenerIdUsuario(String email);
    UserRegisterDTO obtenerUsuarioPorEmail(String email);
    UserRegisterDTO registrarUsuarioSSO(String email, String nombre, String apellido);
}
