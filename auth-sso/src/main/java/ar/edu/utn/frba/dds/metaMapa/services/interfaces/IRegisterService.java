package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;

public interface IRegisterService {
    UserRegisterOutputDTO register(UserRegisterInputDTO inputData);
    UserRegisterOutputDTO registerSSO(String email, String nombre, String apellido);
}
