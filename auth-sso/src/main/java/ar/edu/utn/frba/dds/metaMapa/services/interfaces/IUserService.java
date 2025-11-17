package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;

public interface IUserService {
    Usuario findIfExistUserByEmail(String email);
    UserRegisterOutputDTO findUserByEmailToDTO(String email);
    UserRegisterOutputDTO findUserByIdToDTO(Long id);
}
