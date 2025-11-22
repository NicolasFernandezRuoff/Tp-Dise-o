package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailAlreadyExistsException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.UserRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRegisterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegisterService implements IRegisterService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(RegisterService.class);

    public RegisterService(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegisterOutputDTO register(UserRegisterInputDTO userRegisterInputDTO) {
        logger.info("Registrando usuario: {} {}, {}", userRegisterInputDTO.getNombre(), userRegisterInputDTO.getApellido(), userRegisterInputDTO.getEmail());
        String email = userRegisterInputDTO.getEmail();
        String password = userRegisterInputDTO.getPassword();
        String nombre = userRegisterInputDTO.getNombre();
        String apellido = userRegisterInputDTO.getApellido();

        if(userRepository.findByEmail(email).isPresent()) throw new EmailAlreadyExistsException();
        Usuario usuarioNuevo = Usuario.builder()
                .email(email)
                .rol(Rol.CONTRIBUYENTE) // Supongo que nos vamos a quedar con que los admins se setean en scripts de SQL
                .apellido(apellido)
                .contrasenia(passwordEncoder.encode(password))
                .nombre(nombre)
                .build();

        Usuario usuarioGuardado = userRepository.save(usuarioNuevo);
        return UserRegisterOutputDTO.builder()
                .email(usuarioGuardado.getEmail())
                .id(usuarioGuardado.getId())
                .nombre(usuarioGuardado.getNombre())
                .apellido(usuarioGuardado.getApellido())
                .rol(usuarioGuardado.getRol())
                .build();
    }

    @Override
    public UserRegisterOutputDTO registerSSO(String email, String nombre, String apellido) {
        if(userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException();
        }

        Usuario usuarioNuevo = Usuario.builder()
                .email(email)
                .rol(Rol.CONTRIBUYENTE)
                .apellido(apellido)
                .nombre(nombre)
                .contrasenia(null) // Usuarios SSO no tienen contraseña
                .build();

        Usuario usuarioGuardado = userRepository.save(usuarioNuevo);
        logger.info("Usuario registrado: {}{}, {}", userRegisterInputDTO.getNombre(), userRegisterInputDTO.getApellido(), userRegisterInputDTO.getEmail());
        return UserRegisterOutputDTO.builder()
                .email(usuarioGuardado.getEmail())
                .id(usuarioGuardado.getId())
                .nombre(usuarioGuardado.getNombre())
                .apellido(usuarioGuardado.getApellido())
                .rol(usuarioGuardado.getRol())
                .build();
    }
}
