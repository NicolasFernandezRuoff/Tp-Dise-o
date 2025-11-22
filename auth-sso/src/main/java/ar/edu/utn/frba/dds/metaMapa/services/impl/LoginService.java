package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.GlobalExceptionHandler;
import ar.edu.utn.frba.dds.metaMapa.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.UserRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ILoginService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements ILoginService {
    private final IUserService userService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(LoginService.class);

    public LoginService(IUserService userService) {
        this.userService = userService;
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Usuario authenticateUser(String email, String password) {
        logger.info("Autenticando usuario: {}", email);
        Usuario user = userService.findIfExistUserByEmail(email);
        if(!bCryptPasswordEncoder.matches(password, user.getContrasenia()))
            throw new InvalidPasswordException();

        return user;
    }

    @Override
    public Rol obtenerRolDe(String email) {
        Usuario user = userService.findIfExistUserByEmail(email);
        return user.getRol();
    }

}
