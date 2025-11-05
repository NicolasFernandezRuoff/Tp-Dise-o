package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;

import java.util.Optional;

public interface ILoginService {
    Usuario authenticateUser(String email, String password);
    Usuario findIfExistUserByEmail(String email);
}
