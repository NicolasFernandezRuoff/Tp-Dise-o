package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.UserRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ILoginService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService implements ILoginService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public LoginService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Usuario authenticateUser(String email, String password) {
        Usuario user = findIfExistUserByEmail(email);
        if(!bCryptPasswordEncoder.matches(user.getContrasenia(), password))
            throw new InvalidPasswordException();

        return user;
    }

    @Override
    public Usuario findIfExistUserByEmail(String email) {
        Optional<Usuario> userOpt = userRepository.findByEmail(email);
        if(userOpt.isEmpty()) throw new EmailNotFoundException(email);

        return userOpt.get();
    }
}
