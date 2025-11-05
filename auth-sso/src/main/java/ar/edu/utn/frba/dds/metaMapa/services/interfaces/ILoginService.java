package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;

public interface ILoginService {
    Usuario authenticateUser(String email, String password);
}
